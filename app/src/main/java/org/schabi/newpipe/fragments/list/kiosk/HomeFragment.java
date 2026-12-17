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
import org.schabi.newpipe.util.ServiceHelper;

import java.util.Locale;
import java.util.Set;

/**
 * PLAYZEN's Home discovery feed. It prefers a non-live kiosk when a service's default kiosk
 * is a live feed, while retaining the service's native extractor and pagination implementation.
 */
public final class HomeFragment extends KioskFragment {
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
        if (selectDiscoveryKiosk()) {
            reloadContent();
        }
    }

    private boolean selectDiscoveryKiosk() {
        try {
            final int selectedServiceId = ServiceHelper.getSelectedServiceId(requireContext());
            final StreamingService service = NewPipe.getService(selectedServiceId);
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
            if (selectedKiosk == null || selectedKiosk.isEmpty()) {
                throw new IllegalStateException(
                        "The selected service does not expose a Home kiosk");
            }

            final String selectedUrl = kioskList.getListLinkHandlerFactoryByType(selectedKiosk)
                    .fromId(selectedKiosk).getUrl();
            final boolean changed = serviceId != selectedServiceId
                    || !selectedKiosk.equals(kioskId)
                    || !selectedUrl.equals(url);
            if (!changed) {
                return false;
            }

            serviceId = selectedServiceId;
            kioskId = selectedKiosk;
            url = selectedUrl;
            kioskTranslatedName = requireContext().getString(R.string.home);
            name = kioskTranslatedName;
            currentInfo = null;
            currentNextPage = null;
            return true;
        } catch (final ExtractionException | RuntimeException e) {
            showError(new ErrorInfo(e, UserAction.REQUESTED_KIOSK,
                    "Selecting PLAYZEN Home discovery feed"));
            return false;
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
