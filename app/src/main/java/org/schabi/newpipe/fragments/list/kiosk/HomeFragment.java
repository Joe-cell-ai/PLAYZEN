/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package org.schabi.newpipe.fragments.list.kiosk;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.preference.PreferenceManager;

import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.schedulers.Schedulers;
import org.schabi.newpipe.NewPipeDatabase;
import org.schabi.newpipe.R;
import org.schabi.newpipe.database.feed.model.FeedGroupEntity;
import org.schabi.newpipe.database.history.model.StreamHistoryEntry;
import org.schabi.newpipe.database.stream.model.StreamStateEntity;
import org.schabi.newpipe.database.subscription.SubscriptionEntity;
import org.schabi.newpipe.error.ErrorInfo;
import org.schabi.newpipe.error.UserAction;
import org.schabi.newpipe.extractor.InfoItem;
import org.schabi.newpipe.extractor.ListExtractor;
import org.schabi.newpipe.extractor.NewPipe;
import org.schabi.newpipe.extractor.StreamingService;
import org.schabi.newpipe.extractor.exceptions.ExtractionException;
import org.schabi.newpipe.extractor.kiosk.KioskInfo;
import org.schabi.newpipe.extractor.kiosk.KioskList;
import org.schabi.newpipe.extractor.stream.StreamInfoItem;
import org.schabi.newpipe.local.feed.FeedDatabaseManager;
import org.schabi.newpipe.local.history.HistoryRecordManager;
import org.schabi.newpipe.util.Localization;
import org.schabi.newpipe.util.ServiceHelper;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/**
 * PLAYZEN Home discovery feed with local, privacy-respecting recommendation ranking.
 *
 * The extractor supplies the videos. Local watch history, subscribed channels and enabled
 * search history only influence their ordering; no history is uploaded or sent to a service.
 */
public final class HomeFragment extends DefaultKioskFragment {
    private static final String TRENDING = "trending";
    private static final String POPULAR = "popular";
    private static final String KIOSK_LIVE = "live";
    private static final String KIOSK_MOVIES = "trending_movies_and_shows";
    private static final String KIOSK_MUSIC = "trending_music";
    private static final String LIVE = "live";
    private static final int MAX_HISTORY_SIGNALS = 96;
    private static final int MAX_SEARCH_INTERESTS = 20;
    private static final int MAX_SUBSCRIPTION_ITEMS = 60;
    private boolean showingSavedList;
    private static final String SECTION_FOR_YOU = "for_you";
    private static final String SECTION_CONTINUE = "continue";
    private static final String SECTION_SUBSCRIPTIONS = "subscriptions";
    private static final String SECTION_LIVE = "live";
    private static final String SECTION_MOVIES = "movies";
    private static final String SECTION_MUSIC = "music";

    private final CompositeDisposable personalizationDisposables = new CompositeDisposable();
    private Map<String, Integer> channelAffinity = Collections.emptyMap();
    private List<String> searchInterests = Collections.emptyList();
    private Map<String, Integer> topicAffinity = Collections.emptyMap();
    private List<StreamInfoItem> continueItems = Collections.emptyList();
    private List<StreamInfoItem> subscriptionItems = Collections.emptyList();
    private final List<InfoItem> sourceItems = new ArrayList<>();
    private String selectedSection = SECTION_FOR_YOU;
    private boolean personalizationReady;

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
        // Reload on every return so newly watched videos and feed updates show up.
        personalizationDisposables.clear();
        loadPersonalizationSignals();
    }

    @Override
    public void onDestroy() {
        personalizationDisposables.dispose();
        super.onDestroy();
    }

    @Override
    public void handleResult(@NonNull final KioskInfo result) {
        if (showingSavedList) {
            // Keep the list on screen; the new one is used the next time Home loads.
            showingSavedList = false;
            isLoading.set(false);
            hideLoading();
            showListFooter(hasMoreItems());
            saveList(result.getRelatedItems());
            return;
        }
        super.handleResult(result);
        saveList(result.getRelatedItems());
        sourceItems.clear();
        sourceItems.addAll(infoListAdapter.getItemsList());
        rankCurrentItems();
    }

    @Override
    public void startLoading(final boolean forceLoad) {
        super.startLoading(forceLoad); // starts the refresh in the background
        showingSavedList = false;
        if (forceLoad) {
            return; // Pull to refresh shows the new videos.
        }
        final List<StreamInfoItem> saved = readSavedList();
        if (!saved.isEmpty()) {
            showingSavedList = true;
            sourceItems.clear();
            sourceItems.addAll(saved);
            infoListAdapter.getItemsList().addAll(saved);
            infoListAdapter.notifyDataSetChanged();
            hideLoading();
            rankCurrentItems();
        }
    }

    private File savedListFile() {
        final String country = Localization.getPreferredContentCountry(requireContext())
                .getCountryCode();
        return new File(requireContext().getCacheDir(),
                "home_" + serviceId + "_" + kioskId + "_" + country);
    }

    @SuppressWarnings("unchecked")
    private List<StreamInfoItem> readSavedList() {
        final File file = savedListFile();
        if (!file.exists()) {
            return Collections.emptyList();
        }
        try (ObjectInputStream input = new ObjectInputStream(new FileInputStream(file))) {
            return (List<StreamInfoItem>) input.readObject();
        } catch (final IOException | ClassNotFoundException | ClassCastException e) {
            Log.w(TAG, "Could not read the saved Home list", e);
            return Collections.emptyList();
        }
    }

    private void saveList(final List<StreamInfoItem> items) {
        if (items.isEmpty()) {
            return;
        }
        final File file = savedListFile();
        final ArrayList<StreamInfoItem> copy = new ArrayList<>(items);
        Schedulers.io().scheduleDirect(() -> {
            try (ObjectOutputStream output =
                         new ObjectOutputStream(new FileOutputStream(file))) {
                output.writeObject(copy);
            } catch (final IOException e) {
                Log.w(TAG, "Could not save the Home list", e);
            }
        });
    }

    @Override
    public void showEmptyState() {
        // The section chips live in the list header. The default empty screen hides the list,
        // which would leave no way to switch to another section.
        isLoading.set(false);
        hideLoading();
    }

    @Override
    public void handleNextItems(
            @NonNull final ListExtractor.InfoItemsPage<StreamInfoItem> result
    ) {
        super.handleNextItems(result);
        for (final InfoItem item : result.getItems()) {
            if (!sourceItems.contains(item)) {
                sourceItems.add(item);
            }
        }
        rankCurrentItems();
    }

    private boolean selectDiscoveryKiosk() {
        try {
            final int selectedServiceId = ServiceHelper.getSelectedServiceId(requireContext());
            final StreamingService service = NewPipe.getService(selectedServiceId);
            final KioskList kioskList = service.getKioskList();
            final Set<String> availableKiosks = kioskList.getAvailableKiosks();

            // Category tabs load their own list; For You is built on Music.
            final String wanted;
            if (SECTION_LIVE.equals(selectedSection)) {
                wanted = KIOSK_LIVE;
            } else if (SECTION_MOVIES.equals(selectedSection)) {
                wanted = KIOSK_MOVIES;
            } else if (SECTION_MUSIC.equals(selectedSection)
                    || SECTION_FOR_YOU.equals(selectedSection) || kioskId.isEmpty()) {
                wanted = KIOSK_MUSIC;
            } else {
                // Continue watching and Subscriptions are local; keep the loaded list.
                wanted = kioskId;
            }

            String selectedKiosk = availableKiosks.contains(wanted)
                    ? wanted : kioskList.getDefaultKioskId();
            if (!availableKiosks.contains(wanted) && (selectedKiosk == null
                    || selectedKiosk.toLowerCase(Locale.ROOT).contains(LIVE))) {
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
            kioskTranslatedName = requireContext().getString(R.string.home);
            name = kioskTranslatedName;

            final boolean changed = serviceId != selectedServiceId
                    || !selectedKiosk.equals(kioskId)
                    || !selectedUrl.equals(url);
            if (!changed) {
                return false;
            }

            serviceId = selectedServiceId;
            kioskId = selectedKiosk;
            url = selectedUrl;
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

    @Override
    protected Supplier<View> getListHeaderSupplier() {
        return () -> {
            final HorizontalScrollView scrollView =
                    new HorizontalScrollView(requireContext());
            scrollView.setHorizontalScrollBarEnabled(false);
            final LinearLayout sectionRow = new LinearLayout(requireContext());
            sectionRow.setOrientation(LinearLayout.HORIZONTAL);
            sectionRow.setGravity(Gravity.CENTER_VERTICAL);
            sectionRow.setPadding(dp(12), dp(8), dp(12), dp(8));
            addSectionChip(sectionRow, R.string.home_section_for_you, SECTION_FOR_YOU);
            addSectionChip(sectionRow, R.string.home_section_continue_watching, SECTION_CONTINUE);
            addSectionChip(sectionRow, R.string.home_section_subscriptions, SECTION_SUBSCRIPTIONS);
            addSectionChip(sectionRow, R.string.home_section_live, SECTION_LIVE);
            addSectionChip(sectionRow, R.string.home_section_movies, SECTION_MOVIES);
            addSectionChip(sectionRow, R.string.home_section_music, SECTION_MUSIC);
            scrollView.addView(sectionRow);
            return scrollView;
        };
    }

    private int dp(final int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void addSectionChip(final LinearLayout group, final int labelId,
                                final String section) {
        final AppCompatTextView chip = new AppCompatTextView(requireContext());
        chip.setText(labelId);
        chip.setGravity(Gravity.CENTER);
        chip.setTextSize(14);
        chip.setPadding(dp(14), dp(8), dp(14), dp(8));
        chip.setClickable(true);
        chip.setFocusable(true);
        chip.setContentDescription(getString(labelId));
        updateSectionChipStyle(chip, selectedSection.equals(section));
        chip.setOnClickListener(view -> {
            if (selectedSection.equals(section)) {
                return;
            }
            selectedSection = section;
            for (int index = 0; index < group.getChildCount(); index++) {
                final View child = group.getChildAt(index);
                updateSectionChipStyle(child,
                        section.equals(child.getTag()));
            }
            if (selectDiscoveryKiosk()) {
                sourceItems.clear();
                startLoading(false);
            } else {
                rankCurrentItems();
            }
        });
        chip.setTag(section);
        final LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMarginEnd(dp(8));
        group.addView(chip, params);
    }

    private void updateSectionChipStyle(@NonNull final View view,
                                        final boolean selected) {
        final TypedValue accentValue = new TypedValue();
        final int accentColor = requireContext().getTheme().resolveAttribute(
                androidx.appcompat.R.attr.colorAccent, accentValue, true)
                ? (accentValue.resourceId != 0
                ? androidx.core.content.ContextCompat.getColor(requireContext(),
                accentValue.resourceId) : accentValue.data)
                : 0xffe50914;
        final GradientDrawable background = new GradientDrawable();
        background.setShape(GradientDrawable.RECTANGLE);
        background.setCornerRadius(dp(24));
        background.setColor(selected ? accentColor : 0x00000000);
        background.setStroke(dp(1), accentColor);
        view.setBackground(background);
        if (view instanceof AppCompatTextView) {
            ((AppCompatTextView) view).setTextColor(selected
                    ? android.graphics.Color.WHITE : resolvePrimaryTextColor());
        }
        view.setSelected(selected);
    }

    private int resolvePrimaryTextColor() {
        final TypedValue textColor = new TypedValue();
        if (requireContext().getTheme().resolveAttribute(
                android.R.attr.textColorPrimary, textColor, true)) {
            if (textColor.resourceId != 0) {
                return androidx.core.content.ContextCompat.getColor(
                        requireContext(), textColor.resourceId);
            }
            return textColor.data;
        }
        return android.graphics.Color.WHITE;
    }

    private void loadPersonalizationSignals() {
        final Context context = requireContext();
        final SharedPreferences preferences =
                PreferenceManager.getDefaultSharedPreferences(context);
        final HistoryRecordManager historyManager = new HistoryRecordManager(context);

        final Single<List<StreamHistoryEntry>> watchHistory;
        if (preferences.getBoolean(context.getString(R.string.enable_watch_history_key), false)) {
            watchHistory = historyManager.getStreamHistorySortedById()
                    .firstOrError()
                    .map(entries -> new ArrayList<>(entries));
        } else {
            watchHistory = Single.just(Collections.emptyList());
        }

        final Single<List<String>> searchHistory;
        if (preferences.getBoolean(context.getString(R.string.enable_search_history_key), false)) {
            searchHistory = historyManager.getRelatedSearches(
                    "", MAX_SEARCH_INTERESTS, MAX_SEARCH_INTERESTS)
                    .firstOrError()
                    .map(entries -> new ArrayList<>(entries));
        } else {
            searchHistory = Single.just(Collections.emptyList());
        }

        final Single<List<SubscriptionEntity>> subscriptions =
                NewPipeDatabase.getInstance(context).subscriptionDAO().getAll().firstOrError();
        final Single<List<StreamStateEntity>> streamStates =
                NewPipeDatabase.getInstance(context).streamStateDAO().getAll().firstOrError();
        // Latest uploads already stored by the subscription feed ("What's New").
        final Single<List<StreamInfoItem>> feed = new FeedDatabaseManager(context)
                .getStreams(FeedGroupEntity.GROUP_ALL_ID, true, true, false)
                .map(streams -> {
                    final List<StreamInfoItem> items = new ArrayList<>(streams.size());
                    streams.stream().limit(MAX_SUBSCRIPTION_ITEMS)
                            .forEach(s -> items.add(s.getStream().toStreamInfoItem()));
                    return items;
                })
                .defaultIfEmpty(Collections.emptyList());

        personalizationDisposables.add(Single.zip(
                watchHistory,
                subscriptions,
                searchHistory,
                streamStates,
                feed,
                HomeFragment::buildPersonalizationSignals
        ).subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(signals -> {
                    channelAffinity = signals.channelAffinity;
                    searchInterests = signals.searchInterests;
                    topicAffinity = signals.topicAffinity;
                    continueItems = signals.continueItems;
                    subscriptionItems = signals.subscriptionItems;
                    final boolean firstTime = !personalizationReady;
                    personalizationReady = true;
                    // Do not re-sort For You every time the user returns from a video.
                    if (firstTime || !SECTION_FOR_YOU.equals(selectedSection)) {
                        rankCurrentItems();
                    }
                }, throwable -> {
                    // Discovery remains usable when local personalization data is unavailable.
                    personalizationReady = true;
                    rankCurrentItems();
                }));
    }

    private static PersonalizationSignals buildPersonalizationSignals(
            final List<StreamHistoryEntry> historyEntries,
            final List<SubscriptionEntity> subscriptions,
            final List<String> searches,
            final List<StreamStateEntity> streamStates,
            final List<StreamInfoItem> feedItems
    ) {
        final Map<String, Integer> affinity = new HashMap<>();
        final List<StreamHistoryEntry> recentHistory = new ArrayList<>(historyEntries);
        recentHistory.sort((left, right) ->
                right.getAccessDate().compareTo(left.getAccessDate()));

        int historyPosition = 0;
        for (final StreamHistoryEntry entry : recentHistory) {
            final String uploader = normalize(entry.getStreamEntity().getUploader());
            if (!uploader.isEmpty()) {
                final int recencyScore = Math.max(1, 24 - Math.min(23, historyPosition / 4));
                final int repeatScore = (int) Math.min(20L, entry.getRepeatCount());
                affinity.merge(uploader, recencyScore + repeatScore, Integer::sum);
            }
            historyPosition++;
            if (historyPosition >= MAX_HISTORY_SIGNALS) {
                break;
            }
        }

        for (final SubscriptionEntity subscription : subscriptions) {
            final String channel = normalize(subscription.getName());
            if (!channel.isEmpty()) {
                affinity.merge(channel, 32, Integer::sum);
            }
        }

        final Map<String, Integer> topics = new HashMap<>();
        int topicPosition = 0;
        for (final StreamHistoryEntry entry : recentHistory) {
            if (topicPosition >= MAX_HISTORY_SIGNALS) {
                break;
            }
            final int recencyWeight = Math.max(1, 12 - Math.min(11, topicPosition / 8));
            addTopicTerms(topics, entry.getStreamEntity().getTitle(),
                    recencyWeight + (int) Math.min(8L, entry.getRepeatCount() * 2));
            topicPosition++;
        }

        final Map<Long, StreamStateEntity> stateByStream = new HashMap<>();
        for (final StreamStateEntity state : streamStates) {
            stateByStream.put(state.getStreamUid(), state);
        }
        final List<StreamInfoItem> continueWatching = new ArrayList<>();
        final Set<Long> seenIds = new HashSet<>();
        for (final StreamHistoryEntry entry : recentHistory) {
            final StreamStateEntity state = stateByStream.get(entry.getStreamEntity().getUid());
            if (state != null && !state.isFinished(entry.getStreamEntity().getDuration())
                    && seenIds.add(state.getStreamUid())) {
                continueWatching.add(entry.getStreamEntity().toStreamInfoItem());
            }
        }

        final List<String> interests = new ArrayList<>();
        for (final String search : searches) {
            final String term = normalize(search);
            if (term.length() >= 3 && !interests.contains(term)) {
                interests.add(term);
            }
            if (interests.size() >= MAX_SEARCH_INTERESTS) {
                break;
            }
        }

        for (final String search : searches) {
            addTopicTerms(topics, search, 8);
        }

        return new PersonalizationSignals(affinity, interests, topics,
                continueWatching, feedItems);
    }

    private static void addTopicTerms(final Map<String, Integer> topics,
                                      @Nullable final String text,
                                      final int weight) {
        if (text == null || text.isEmpty()) {
            return;
        }
        final String[] words = normalize(text).split("[^\\p{L}\\p{N}]+");
        for (final String word : words) {
            if (word.length() >= 3 && !isCommonWord(word)) {
                topics.merge(word, weight, Integer::sum);
            }
        }
    }

    private static boolean isCommonWord(final String word) {
        return ("|the|and|for|with|from|this|that|you|your|are|was|how|what|why|new|video|official|"
                + "episode|full|part|").contains("|" + word + "|");
    }

    private void rankCurrentItems() {
        if (!personalizationReady || infoListAdapter == null) {
            return;
        }

        final List<InfoItem> visibleItems = infoListAdapter.getItemsList();
        visibleItems.clear();
        visibleItems.addAll(itemsForSelectedSection());
        if (SECTION_FOR_YOU.equals(selectedSection)) {
            // Preserve discovery order for new users without personalization signals.
            if (!channelAffinity.isEmpty() || !topicAffinity.isEmpty()
                    || !searchInterests.isEmpty()) {
                // Score each item once; scoring inside the comparator repeats string work.
                final Map<InfoItem, Integer> scores = new IdentityHashMap<>();
                for (final InfoItem item : visibleItems) {
                    scores.put(item, recommendationScore(item));
                }
                visibleItems.sort((left, right) ->
                        Integer.compare(scores.get(right), scores.get(left)));
            }
            final List<InfoItem> diversified = new ArrayList<>(visibleItems.size());
            final List<InfoItem> deferred = new ArrayList<>();
            final Map<String, Integer> seenChannels = new HashMap<>();
            final Set<String> seenStreams = new HashSet<>();
            for (final InfoItem item : visibleItems) {
                final StreamInfoItem stream = (StreamInfoItem) item;
                if (!seenStreams.add(streamKey(stream.getServiceId(), stream.getUrl()))) {
                    continue;
                }
                final String channel = normalize(stream.getUploaderName());
                final int seen = seenChannels.getOrDefault(channel, 0);
                if (!channel.isEmpty() && seen >= 2) {
                    deferred.add(item);
                } else {
                    diversified.add(item);
                    seenChannels.put(channel, seen + 1);
                }
            }
            diversified.addAll(deferred);
            visibleItems.clear();
            visibleItems.addAll(diversified);
        }
        infoListAdapter.notifyDataSetChanged();
    }

    private List<InfoItem> itemsForSelectedSection() {
        final List<InfoItem> items = new ArrayList<>();
        if (SECTION_CONTINUE.equals(selectedSection)) {
            items.addAll(continueItems);
        } else if (SECTION_SUBSCRIPTIONS.equals(selectedSection)) {
            items.addAll(subscriptionItems);
        } else {
            for (final InfoItem item : sourceItems) {
                if (item instanceof StreamInfoItem) {
                    items.add(item);
                }
            }
            if (SECTION_FOR_YOU.equals(selectedSection)) {
                // Duplicates are removed by rankCurrentItems().
                items.addAll(subscriptionItems);
            }
        }
        return items;
    }

    private static String streamKey(final int serviceId, @Nullable final String url) {
        return serviceId + "|" + (url == null ? "" : url);
    }

    private int recommendationScore(final InfoItem item) {
        if (!(item instanceof StreamInfoItem)) {
            return 0;
        }

        final StreamInfoItem stream = (StreamInfoItem) item;
        int score = channelAffinity.getOrDefault(normalize(stream.getUploaderName()), 0);
        final String title = normalize(stream.getName());
        for (final String interest : searchInterests) {
            if (title.contains(interest)) {
                score += 12;
            }
        }
        final String[] titleTerms = title.split("[^\\p{L}\\p{N}]+");
        for (final String term : titleTerms) {
            score += topicAffinity.getOrDefault(term, 0);
        }
        return score;
    }

    private static String normalize(@Nullable final String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    private static final class PersonalizationSignals {
        private final Map<String, Integer> channelAffinity;
        private final List<String> searchInterests;
        private final Map<String, Integer> topicAffinity;
        private final List<StreamInfoItem> continueItems;
        private final List<StreamInfoItem> subscriptionItems;

        private PersonalizationSignals(
                final Map<String, Integer> channelAffinity,
                final List<String> searchInterests,
                final Map<String, Integer> topicAffinity,
                final List<StreamInfoItem> continueItems,
                final List<StreamInfoItem> subscriptionItems
        ) {
            this.channelAffinity = channelAffinity;
            this.searchInterests = searchInterests;
            this.topicAffinity = topicAffinity;
            this.continueItems = continueItems;
            this.subscriptionItems = subscriptionItems;
        }
    }
}
