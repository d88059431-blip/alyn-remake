package ro.alynsampmobile.launcher.ui.fragment;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.joom.paranoid.Obfuscate;

import java.util.ArrayList;
import java.util.List;

import ro.alynsampmobile.launcher.R;
import ro.alynsampmobile.launcher.ui.adapter.ServerPickerAdapter;
import ro.alynsampmobile.launcher.utils.Utils;

@Obfuscate
public class ServersPageFragment extends Fragment {

    private String selectedServer = "SERVER 1";
    private TextView selectedServerLabel;
    private ServerPickerAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_servers_page, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView serversView = view.findViewById(R.id.serversView);
        selectedServerLabel = view.findViewById(R.id.selectedServerLabel);
        MaterialButton playNowButton = view.findViewById(R.id.playNowButton);

        serversView.setLayoutManager(new LinearLayoutManager(requireContext()));
        serversView.setHasFixedSize(true);

        List<ServerPickerAdapter.DataClass> servers = new ArrayList<>();
        servers.add(new ServerPickerAdapter.DataClass("SERVER 1", R.drawable.partners));
        servers.add(new ServerPickerAdapter.DataClass("SERVER 2", R.drawable.favorite));

        adapter = new ServerPickerAdapter(servers, this::selectServer);
        serversView.setAdapter(adapter);

        selectServer("SERVER 1");

        requireActivity()
                .getSharedPreferences("samp_settings", Context.MODE_PRIVATE)
                .edit()
                .putInt("samp_version", 1)
                .putBoolean("offline_mode", false)
                .apply();

        playNowButton.setOnClickListener(v -> launchSelectedServer());
    }

    private void selectServer(String server) {
        selectedServer = server;
        if (selectedServerLabel != null) {
            selectedServerLabel.setText("SELECTED: " + server);
        }
    }

    private void launchSelectedServer() {
        if (!"SERVER 1".equals(selectedServer)) {
            Toast.makeText(requireContext(),
                    "SERVER 2 will be available later.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        Context context = requireContext();

        String nickname = context
                .getSharedPreferences("samp_settings", Context.MODE_PRIVATE)
                .getString("nick_name", "samp_player");

        if (nickname == null || nickname.trim().isEmpty()) {
            nickname = "samp_player";
        }

        context.getSharedPreferences("samp_settings", Context.MODE_PRIVATE)
                .edit()
                .putString("nick_name", nickname)
                .putInt("samp_version", 1)
                .putBoolean("offline_mode", false)
                .apply();

        context.getSharedPreferences("samp_server", Context.MODE_PRIVATE)
                .edit()
                .putString("host", "51.83.49.125")
                .putString("port", "29411")
                .putString("password", "")
                .apply();

        Utils.saveSettings(context);

        try {
            Intent intent = new Intent(context, ro.alynsampmobile.game.SAMP.class);
            intent.putExtra("extra_check", "alynsampmobile1337");
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(context, "Game launch failed: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }
}
