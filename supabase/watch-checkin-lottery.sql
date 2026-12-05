-- =====================================================================
-- 腕抽 · 手表签到 / 抽奖后端迁移
-- 目标库：Supabase 项目 dtqvmhknipzqbuflutob
-- 用法：Supabase 控制台 → SQL Editor → 粘贴本文件 → 执行一次（幂等，可重复运行）
-- 说明：复用既有守卫 watch_guard(p_code) 解析已授权用户；不改既有登录/配对链路。
-- =====================================================================

-- 1. profiles 补经验列（金币 coin、余额 balance 已存在；经验列原先缺失）
alter table public.profiles
  add column if not exists exp integer not null default 0;

-- 2. 签到 / 抽奖记录表（手表端 Supabase 链路，与网页端 GitHub JSON 记录相互独立）
create table if not exists public.watch_checkin_records (
  id         bigserial primary key,
  uid        text not null,
  type       text not null check (type in ('checkin', 'lottery')),
  date       date not null default current_date,
  coin       integer not null default 0,
  exp        integer not null default 0,
  label      text,
  days       integer not null default 0,
  ts         bigint not null default (extract(epoch from now()) * 1000)::bigint,
  created_at timestamptz not null default now()
);

create index if not exists idx_wcr_uid_date
  on public.watch_checkin_records (uid, date desc);

-- 签到当天每人仅一条；抽奖当天允许多次（每日 5 次），不纳入唯一约束
alter table public.watch_checkin_records
  drop constraint if exists watch_checkin_records_uid_type_date_key;
create unique index if not exists uq_wcr_checkin
  on public.watch_checkin_records (uid, date)
  where type = 'checkin';

-- 3. 内部辅助：连续签到天数（不含今天）
create or replace function public.watch_checkin_streak(p_uid text)
returns integer
language plpgsql
security definer
set search_path = public
as $function$
declare
  v_streak integer := 0;
  d date;
begin
  d := current_date - 1;
  loop
    if exists(
      select 1 from public.watch_checkin_records
      where uid = p_uid and type = 'checkin' and date = d
    ) then
      v_streak := v_streak + 1;
      d := d - 1;
    else
      exit;
    end if;
    exit when v_streak > 400;
  end loop;
  return v_streak;
end;
$function$;

-- 4. 每日签到：当天幂等；首次签到 +10 金币 +10 经验，返回连续天数
create or replace function public.watch_checkin(p_code text)
returns jsonb
language plpgsql
security definer
set search_path = public
as $function$
declare
  v_uid    text;
  v_streak integer;
  v_exists boolean;
  v_coin   integer;
  v_exp    integer;
begin
  v_uid := watch_guard(p_code);

  select exists(
    select 1 from public.watch_checkin_records
    where uid = v_uid and type = 'checkin' and date = current_date
  ) into v_exists;

  v_streak := public.watch_checkin_streak(v_uid);
  select coin, exp into v_coin, v_exp from public.profiles where uid = v_uid;

  if v_exists then
    return jsonb_build_object(
      'coin',  coalesce(v_coin, 0),
      'exp',   coalesce(v_exp, 0),
      'days',  v_streak + 1,
      'label', '今日已签到'
    );
  end if;

  insert into public.watch_checkin_records (uid, type, date, coin, exp, label, days)
  values (v_uid, 'checkin', current_date, 10, 10,
          '签到成功 +10 金币 +10 经验', v_streak + 1);

  update public.profiles
     set coin = coin + 10, exp = exp + 10
   where uid = v_uid;

  select coin, exp into v_coin, v_exp from public.profiles where uid = v_uid;
  return jsonb_build_object(
    'coin',  coalesce(v_coin, 0),
    'exp',   coalesce(v_exp, 0),
    'days',  v_streak + 1,
    'label', '签到成功 +10 金币 +10 经验'
  );
end;
$function$;

-- 5. 每日免费抽奖：当天最多 5 次；奖励统一计入积分（coin），奖池 5/10/15/20/30 积分
create or replace function public.watch_lottery(p_code text)
returns jsonb
language plpgsql
security definer
set search_path = public
as $function$
declare
  v_uid    text;
  v_coin   integer;
  v_label  text;
  v_rand   integer;
  v_count  integer;
  v_today  date := current_date;
  v_max    integer := 5;
begin
  v_uid := watch_guard(p_code);

  select count(*) into v_count
    from public.watch_checkin_records
   where uid = v_uid and type = 'lottery' and date = v_today;

  if v_count >= v_max then
    raise exception '今日免费抽奖次数已用完，明天再来';
  end if;

  v_rand := floor(random() * 5)::int;
  if     v_rand = 0 then v_coin := 5;  v_label := '5 积分';
  elsif  v_rand = 1 then v_coin := 10; v_label := '10 积分';
  elsif  v_rand = 2 then v_coin := 15; v_label := '15 积分';
  elsif  v_rand = 3 then v_coin := 20; v_label := '20 积分';
  else                   v_coin := 30; v_label := '30 积分';
  end if;

  insert into public.watch_checkin_records (uid, type, date, coin, exp, label, days)
  values (v_uid, 'lottery', v_today, v_coin, 0, v_label, 0);

  update public.profiles
     set coin = coin + v_coin
   where uid = v_uid;

  return jsonb_build_object(
    'coin',  v_coin,
    'exp',   0,
    'label', v_label,
    'date',  to_char(v_today, 'YYYY-MM-DD'),
    'ts',    (extract(epoch from now()) * 1000)::bigint,
    'used',  v_count + 1,
    'left',  v_max - v_count - 1
  );
end;
$function$;

-- 6. 我的签到 / 抽奖记录（最近 10 条，供手表首页历史展示）
create or replace function public.watch_my_records(p_code text)
returns jsonb
language plpgsql
security definer
set search_path = public
as $function$
declare
  v_uid text;
begin
  v_uid := watch_guard(p_code);

  return (
    select coalesce(
      jsonb_agg(
        jsonb_build_object(
          'type',  type,
          'label', label,
          'coin',  coin,
          'exp',   exp,
          'date',  to_char(date, 'YYYY-MM-DD'),
          'ts',    ts
        ) order by ts desc
      ),
      '[]'::jsonb
    )
    from (
      select type, label, coin, exp, date, ts
        from public.watch_checkin_records
       where uid = v_uid
       order by ts desc
       limit 10
    ) t
  );
end;
$function$;

-- 7. 增强 watch_profile：补充经验 exp 与连续签到天数 days（向后兼容，仅新增字段）
create or replace function public.watch_profile(p_code text)
returns jsonb
language plpgsql
security definer
set search_path = public
as $function$
declare
  v_uid text;
  v_profile profiles%rowtype;
  v_days integer;
begin
  v_uid := watch_guard(p_code);
  select * into v_profile from profiles where uid = v_uid;
  v_days := public.watch_checkin_streak(v_uid) +
    case when exists(
      select 1 from public.watch_checkin_records
      where uid = v_uid and type = 'checkin' and date = current_date
    ) then 1 else 0 end;
  return jsonb_build_object(
    'uid', v_uid,
    'name', coalesce(v_profile.username, v_uid),
    'email', v_profile.email,
    'role', coalesce(v_profile.role, 'user'),
    'level', coalesce(v_profile.level, ''),
    'balance', coalesce(v_profile.balance, 0),
    'coin', coalesce(v_profile.coin, 0),
    'exp', coalesce(v_profile.exp, 0),
    'days', v_days,
    'lottery_used', (select count(*) from public.watch_checkin_records
      where uid = v_uid and type = 'lottery' and date = current_date),
    'lottery_max', 5,
    'watch_id', v_profile.watch_id
  );
end;
$function$;

-- 8. 授权给前端角色（函数为 security definer，前端仅通过 RPC 调用，不直接读写表）
grant execute on function public.watch_checkin(text)       to anon, authenticated;
grant execute on function public.watch_lottery(text)        to anon, authenticated;
grant execute on function public.watch_my_records(text)     to anon, authenticated;
grant execute on function public.watch_profile(text)        to anon, authenticated;
