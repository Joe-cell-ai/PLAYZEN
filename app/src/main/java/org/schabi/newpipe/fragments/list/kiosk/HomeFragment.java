/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package org.schabi.newpipe.fragments.list.kiosk;

import android.os.Bundle;

import androidx.annotation.Nullable;

import org.schabi.newpipe.R;
import org.schabi.newpipe.error.ErrorInfo;
import org.schabi.newpipe.error.UserAction;
import org.schabi.newpipe.extractor.NewPipe;
import org.schabi.newpipe.extractor.StreamingService;
import org.schabi.newpipe.extractor.exceptions.ExtractionException;
import org.schabi.newpipe.extractor.kiosk.KioskList;
import org.schabi.newpipe.util.KioskTranslator;
import org.schabi.newpipe.util.ServiceHelper;

import java.util.Locale;
import java.util.Set;

/**
 * Home discovery feed. Prefer a non-live discovery kiosk (Trending/Popular) so Home does not
 * open on a live-only feed when a service declares Live as its default kiosk.
 */
public final class HomeFragment extends DefaultKioskFragment {
    private static final String TRENDING = "trending";
    private static final String POPULAR = "popular";
    private static final String LIVE = "live";

    @Override
    public void onCreate(@Nullable final Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        selectDiscoveryKiosk();
    }

    @Override
    public void onResume() {
        super.onResume();
        final int selectedServiceId = ServiceHelper.getSelectedServiceId(requireContext());
        if (serviceId != selectedServiceId) {
            selectDiscoveryKiosk();
            reloadContent();
        } else {
            final String previousKioskId = kioskId;
            selectDiscoveryKiosk();
            if (!previousKioskId.equals(kioskId)) {
                reloadContent();
            }
        }
    }

    private void selectDiscoveryKiosk() {
        try {
            serviceId = ServiceHelper.getSelectedServiceId(requireContext());
            final StreamingService service = NewPipe.getService(serviceId);
            final KioskList kioskList = service.getKioskList();
            final Set<String> availableKiosks = kioskList.getAvailableKiosks();

            String selectedKiosk = kioskList.getDefaultKioskId();
            if (selectedKiosk == null || selectedKiosk.toLowerCase(Locale.ROOT).contains(LIVE)) {
                selectedKiosk = findKiosk(availableKiosks, TRENDING);
                if (selectedKiosk == null) {
                    selectedKiosk = findKiosk(availableKiosks, POPULAR);
                }
                if (selectedKiosk == null) {
                    for (final String candidate : availableKiosks) {
                        if (!candidate.toLowerCase(Locale.ROOT).contains(LIVE)) {
                            selectedKiosk = candidate;
                            break;
                        }
                    }
                }
            }

            if (selectedKiosk == null || selectedKiosk.isEmpty()) {
                selectedKiosk = kioskList.getDefaultKioskId();
            }

            kioskId = selectedKiosk;
            url = kioskList.getListLinkHandlerFactoryByType(kioskId).fromId(kioskId).getUrl();
            kioskTranslatedName = requireContext().getString(R.string.home);
            name = kioskTranslatedName;
            currentInfo = null;
            currentNextPage = null;
        } catch (final ExtractionException | RuntimeException e) {
            showError(new ErrorInfo(e, UserAction.REQUESTED_KIOSK,
                    "Selecting PLAYZEN Home discovery feed"));
        }
    }

    @Nullable
    private String findKiosk(final Set<String> kiosks, final String desired) {
        for (final String candidate : kiosks) {
            if (candidate.toLowerCase(Locale.ROOT).contains(desired)) {
                return candidate;
            }
        }
        return null;
    }
}
