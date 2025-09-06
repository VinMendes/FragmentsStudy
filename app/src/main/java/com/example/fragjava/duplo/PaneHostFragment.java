package com.example.fragjava.duplo;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.example.fragjava.R;

public class PaneHostFragment extends Fragment {

    public interface OnStackChangedListener {
        void onStackChanged();
    }

    private OnStackChangedListener listener;

    public void setOnStackChangedListener(OnStackChangedListener l) {
        this.listener = l;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup c, @Nullable Bundle s) {
        return inf.inflate(R.layout.fragment_pane_host, c, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        // Sempre que a back stack deste host mudar, avisa a Activity
        getChildFragmentManager().addOnBackStackChangedListener(this::notifyParent);
    }

    public void push(Fragment f, String name) {
        getChildFragmentManager().beginTransaction()
                .setReorderingAllowed(true)
                .setCustomAnimations(
                        android.R.anim.fade_in, android.R.anim.fade_out,
                        android.R.anim.fade_in, android.R.anim.fade_out)
                .replace(R.id.pane_container, f, name)
                .addToBackStack(name)
                .commit();
        // listener acima atualizará a Activity quando aplicar
    }

    public void popOne() {
        FragmentManager cfm = getChildFragmentManager();
        if (cfm.getBackStackEntryCount() > 0) {
            cfm.popBackStack();
        }
        // listener chama notifyParent ao concluir
    }

    public void clearAll() {
        getChildFragmentManager()
                .popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
        // listener chama notifyParent ao concluir
    }


    public int getCount() {
        return getChildFragmentManager().getBackStackEntryCount();
    }

    public String getTopTag() {
        Fragment top = getChildFragmentManager().findFragmentById(R.id.pane_container);
        return (top != null && top.getTag() != null) ? top.getTag() : "(vazio)";
    }

    private void notifyParent() {
        if (listener != null) listener.onStackChanged();
    }
}