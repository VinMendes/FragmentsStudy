package com.example.fragjava.duplo;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;

import com.example.fragjava.R;
import com.example.fragjava.ui.FragmentA;
import com.example.fragjava.ui.FragmentB;
import com.example.fragjava.ui.FragmentC;

public class DualStacksActivity extends AppCompatActivity
        implements PaneHostFragment.OnStackChangedListener {

    private PaneHostFragment leftHost;
    private PaneHostFragment rightHost;
    private TextView txtInfo;

    @Override
    protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_dual_stacks); // <<-- CONFIRA ESTE NOME

        txtInfo = requireViewById(R.id.txtInfo);

        // 1) cria os dois hosts imediatamente
        FragmentManager fm = getSupportFragmentManager();
        if (s == null) {
            fm.beginTransaction()
                    .replace(R.id.containerLeft,  new PaneHostFragment(), "HOST_LEFT")
                    .replace(R.id.containerRight, new PaneHostFragment(), "HOST_RIGHT")
                    .commitNow(); // precisamos dos hosts já criados
        }
        leftHost  = (PaneHostFragment) fm.findFragmentByTag("HOST_LEFT");
        rightHost = (PaneHostFragment) fm.findFragmentByTag("HOST_RIGHT");

        // 2) registra callbacks: quando a pilha mudar em qualquer host, atualiza a UI
        if (leftHost != null)  leftHost.setOnStackChangedListener(this);
        if (rightHost != null) rightHost.setOnStackChangedListener(this);

        // 3) BIND de botões com requireViewById (falha cedo se faltar ID)
        Button btnLeftPushA  = requireViewById(R.id.btnLeftPushA);
        Button btnLeftPushB  = requireViewById(R.id.btnLeftPushB);
        Button btnLeftPushC  = requireViewById(R.id.btnLeftPushC);
        Button btnLeftPop    = requireViewById(R.id.btnLeftPop);
        Button btnLeftClear  = requireViewById(R.id.btnLeftClear);

        Button btnRightPushA  = requireViewById(R.id.btnRightPushA);
        Button btnRightPushB  = requireViewById(R.id.btnRightPushB);
        Button btnRightPushC  = requireViewById(R.id.btnRightPushC);
        Button btnRightPop    = requireViewById(R.id.btnRightPop);
        Button btnRightClear  = requireViewById(R.id.btnRightClear);

        Button btnShow = requireViewById(R.id.btnShow);

        // 4) Listeners ESQUERDA
        btnLeftPushA.setOnClickListener(v -> { if (leftHost != null) leftHost.push(new FragmentA(), "A"); });
        btnLeftPushB.setOnClickListener(v -> { if (leftHost != null) leftHost.push(new FragmentB(), "B"); });
        btnLeftPushC.setOnClickListener(v -> { if (leftHost != null) leftHost.push(new FragmentC(), "C"); });

        btnLeftPop.setOnClickListener(v   -> { if (leftHost != null) leftHost.popOne(); });
        btnLeftClear.setOnClickListener(v -> { if (leftHost != null) leftHost.clearAll(); });

        // 5) Listeners DIREITA
        btnRightPushA.setOnClickListener(v -> { if (rightHost != null) rightHost.push(new FragmentA(), "A"); });
        btnRightPushB.setOnClickListener(v -> { if (rightHost != null) rightHost.push(new FragmentB(), "B"); });
        btnRightPushC.setOnClickListener(v -> { if (rightHost != null) rightHost.push(new FragmentC(), "C"); });

        btnRightPop.setOnClickListener(v   -> { if (rightHost != null) rightHost.popOne(); });
        btnRightClear.setOnClickListener(v -> { if (rightHost != null) rightHost.clearAll(); });

        // 6) Mostrar estado (opcional)
        btnShow.setOnClickListener(v -> updateInfo());

        updateInfo(); // estado inicial
    }

    // Chamado por qualquer host quando a pilha dele mudar (push/pop/clear ou remove)
    @Override
    public void onStackChanged() {
        updateInfo();
    }

    private void updateInfo() {
        String lt = (leftHost  != null) ? leftHost.getTopTag()  : "(vazio)";
        int    lc = (leftHost  != null) ? leftHost.getCount()   : 0;
        String rt = (rightHost != null) ? rightHost.getTopTag() : "(vazio)";
        int    rc = (rightHost != null) ? rightHost.getCount()  : 0;

        txtInfo.setText("LEFT stack: " + lc + " | top: " + lt +
                "   ||   RIGHT stack: " + rc + " | top: " + rt);
    }
}