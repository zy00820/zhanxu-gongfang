package com.zhanxu.cloud;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import com.zhanxu.cloud.ui.DiscoverPage;
import com.zhanxu.cloud.ui.DmPage;
import com.zhanxu.cloud.ui.LoginActivity;
import com.zhanxu.cloud.ui.MePage;
import com.zhanxu.cloud.util.Session;

/** 主界面：发现 / 消息 / 我的 三页 */
public class MainActivity extends Activity {

    private FrameLayout container;
    private View pageDiscover, pageDm, pageMe;
    private DiscoverPage discover;
    private DmPage dm;
    private MePage me;
    private int cur = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Session.init(this);
        if (!Session.logged()) {
            startActivity(new android.content.Intent(this, LoginActivity.class));
            finish();
            return;
        }
        setContentView(R.layout.activity_main);
        container = findViewById(R.id.container);
        pageDiscover = getLayoutInflater().inflate(R.layout.page_discover, container, false);
        pageDm = getLayoutInflater().inflate(R.layout.page_dm, container, false);
        pageMe = getLayoutInflater().inflate(R.layout.page_me, container, false);
        container.addView(pageDiscover);
        container.addView(pageDm);
        container.addView(pageMe);
        discover = new DiscoverPage(this, pageDiscover);
        dm = new DmPage(this, pageDm);
        me = new MePage(this, pageMe);
        findViewById(R.id.navDiscover).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { switchTo(0); }
        });
        findViewById(R.id.navDm).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { switchTo(1); }
        });
        findViewById(R.id.navMe).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { switchTo(2); }
        });
        switchTo(0);
    }

    private void switchTo(int idx) {
        cur = idx;
        pageDiscover.setVisibility(idx == 0 ? View.VISIBLE : View.GONE);
        pageDm.setVisibility(idx == 1 ? View.VISIBLE : View.GONE);
        pageMe.setVisibility(idx == 2 ? View.VISIBLE : View.GONE);
        int color = idx == 0 ? 0xFF2563EB : 0xFF6B7280;
        ((TextView) findViewById(R.id.navDiscover)).setTextColor(color);
        ((TextView) findViewById(R.id.navDm)).setTextColor(color);
        ((TextView) findViewById(R.id.navMe)).setTextColor(color);
        if (idx == 0) discover.refresh();
        else if (idx == 1) dm.refresh();
        else me.refresh();
    }

    @Override
    public void onBackPressed() {
        if (cur != 0) {
            switchTo(0);
            return;
        }
        super.onBackPressed();
    }
}
