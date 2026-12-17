/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package org.schabi.newpipe.download;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import org.schabi.newpipe.R;

import us.shandian.giga.service.DownloadManagerService;
import us.shandian.giga.ui.fragment.MissionsFragment;

/**
 * Hosts NewPipe's existing download queue inside the main tab pager.
 */
public final class DownloadsFragment extends Fragment {
    private static final String MISSIONS_FRAGMENT_TAG = "downloads_missions";

    @Nullable
    @Override
    public View onCreateView(@NonNull final LayoutInflater inflater,
                             @Nullable final ViewGroup container,
                             @Nullable final Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_downloads_tab, container, false);
    }

    @Override
    public void onViewCreated(@NonNull final View view,
                              @Nullable final Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        requireContext().startService(
                new Intent(requireContext(), DownloadManagerService.class));

        if (getChildFragmentManager().findFragmentByTag(MISSIONS_FRAGMENT_TAG) == null) {
            getChildFragmentManager().beginTransaction()
                    .replace(R.id.downloads_tab_container, new MissionsFragment(),
                            MISSIONS_FRAGMENT_TAG)
                    .commit();
        }
    }
}
