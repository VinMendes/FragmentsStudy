package com.example.fragjava.simples;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.example.fragjava.R;
import com.example.fragjava.ui.FragmentA;
import com.example.fragjava.ui.FragmentB;
import com.example.fragjava.ui.FragmentC;

public class StackFragmentsActivity extends AppCompatActivity {

    private FragmentManager fm;
    private TextView txtInfo;

    private static final String TAG_A = "A";
    private static final String TAG_B = "B";
    private static final String TAG_C = "C";

    @Override
    protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_stack_fragments);

        fm = getSupportFragmentManager();
        txtInfo = findViewById(R.id.txtInfo);

        Button btnPushA = findViewById(R.id.btnPushA);
        Button btnPushB = findViewById(R.id.btnPushB);
        Button btnPushC = findViewById(R.id.btnPushC);
        Button btnPop   = findViewById(R.id.btnPop);
        Button btnClear = findViewById(R.id.btnClear);
        Button btnShow  = findViewById(R.id.btnShow);

        // PUSH = replace + addToBackStack  (uma entrada a cada push)
        btnPushA.setOnClickListener(v -> push(new FragmentA(), TAG_A));
        btnPushB.setOnClickListener(v -> push(new FragmentB(), TAG_B));
        btnPushC.setOnClickListener(v -> push(new FragmentC(), TAG_C));

        // POP = volta 1 nível (se houver)
        btnPop.setOnClickListener(v -> {
            if (fm.getBackStackEntryCount() > 0) fm.popBackStack();
            updateInfo();
        });

        // CLEAR = limpa toda a pilha (volta pro “vazio”)
        btnClear.setOnClickListener(v -> {
            fm.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
            updateInfo();
        });

        // SHOW = mostra contagem + topo
        btnShow.setOnClickListener(v -> updateInfo());

        // Atualiza label quando a pilha muda
        fm.addOnBackStackChangedListener(this::updateInfo);

        updateInfo(); // estado inicial
    }

    private void push(Fragment f, String name) {
        fm.beginTransaction()
                .setReorderingAllowed(true)
                // animação simples pra visualizar troca
                .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out,
                        android.R.anim.fade_in, android.R.anim.fade_out)
                .replace(R.id.fragmentContainer, f, name)  // mostra só o novo
                .addToBackStack(name)// <-- CRIA UMA ENTRADA NA PILHA
                .commit();
        updateInfo();
    }

    private void updateInfo() {
        int count = fm.getBackStackEntryCount();

        // “Topo visível” = fragment atualmente no container
        Fragment top = fm.findFragmentById(R.id.fragmentContainer);
        String topTag = (top != null && top.getTag() != null) ? top.getTag() : "(vazio)";

        // Obs importante: a back stack conta **transações**, não o fragment atual.
        // Ex.: primeiro push(A) => count=1; POP tira a transação e volta ao “vazio”.
        txtInfo.setText("Back stack: " + count + " | Topo: " + topTag);
    }
}