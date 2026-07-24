package com.neoapps.skijahorina.features.skicenter

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.neoapps.skijahorina.R
import com.neoapps.skijahorina.common.ads.AdClickStore
import com.neoapps.skijahorina.common.ads.AdsConfigFetcher
import com.neoapps.skijahorina.common.ads.AdsPolicyStore
import com.neoapps.skijahorina.common.ads.AdsScreens
import com.neoapps.skijahorina.common.ads.RotatingInterstitialAdManager
import com.neoapps.skijahorina.common.AppAnalytics
import com.neoapps.skijahorina.common.features.FeatureFlagsFetcher
import com.neoapps.skijahorina.common.features.FeatureFlagsStore
import com.neoapps.skijahorina.common.features.FeatureIds
import com.neoapps.skijahorina.common.features.FeatureResorts
import com.neoapps.skijahorina.databinding.FragmentSkiCenterDetailsBinding
import com.neoapps.skijahorina.features.skicenter.camera.CameraViewModel
import com.neoapps.skijahorina.main.MainActivity
import com.neoapps.skijahorina.main.hideToolbarTitle
import kotlinx.coroutines.launch

class SkiCenterDetailsFragment : Fragment() {

    private var bindingProp: FragmentSkiCenterDetailsBinding? = null
    private val binding get() = bindingProp!!
    private var interstitialAdManager: RotatingInterstitialAdManager? = null

    private val viewModel: CameraViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        bindingProp = FragmentSkiCenterDetailsBinding.inflate(inflater, container, false)
        bindClickListeners()
        return binding.root
    }

    override fun onResume() {
        super.onResume()
        (activity as? MainActivity)?.hideToolbarTitle()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        AppAnalytics.logFeatureOpened(AppAnalytics.Feature.HUB)

        interstitialAdManager = RotatingInterstitialAdManager(
            requireContext().applicationContext,
            RotatingInterstitialAdManager.HUB_UNIT_IDS
        ).also { it.preload() }

        viewLifecycleOwner.lifecycleScope.launch {
            AdsConfigFetcher.refreshIfNeeded()
            FeatureFlagsFetcher.refreshIfNeeded()
            if (isAdded) applyFeatureVisibility()
        }

        ResortDashboardBinder.bindHubDashboard(binding, layoutInflater)
        applyFeatureVisibility()

        viewLifecycleOwner.lifecycleScope.launch {
            JahorinaDataFetcher.refreshAll()
            if (!isAdded || bindingProp == null) return@launch
            ResortDashboardBinder.bindHubDashboard(binding, layoutInflater)
            applyFeatureVisibility()
        }

        viewModel.cameraDataList.observe(viewLifecycleOwner) { cameraList ->
            if (bindingProp == null) return@observe
            if (!FeatureFlagsStore.isEnabled(FeatureResorts.JAHORINA, FeatureIds.CAMERAS)) return@observe
            cameraList?.firstOrNull()?.let { firstCamera ->
                Glide.with(binding.hubWebcamPreview)
                    .load(firstCamera.url)
                    .skipMemoryCache(true)
                    .diskCacheStrategy(DiskCacheStrategy.NONE)
                    .centerCrop()
                    .into(binding.hubWebcamPreview)
            }
        }
        viewModel.fetchCameraDataFromFirestore()
    }

    private fun applyFeatureVisibility() {
        if (bindingProp == null) return
        val weatherOn = FeatureFlagsStore.isEnabled(FeatureResorts.JAHORINA, FeatureIds.WEATHER)
        val liftsOn = FeatureFlagsStore.isEnabled(FeatureResorts.JAHORINA, FeatureIds.LIFTS)
        val camerasOn = FeatureFlagsStore.isEnabled(FeatureResorts.JAHORINA, FeatureIds.CAMERAS)

        binding.quickActionWeather.isVisible = weatherOn
        binding.quickActionLifts.isVisible = liftsOn
        binding.hubLiftsCard.isVisible = liftsOn
        binding.quickActionWebcams.isVisible = camerasOn
        binding.hubWebcamsCard.isVisible = camerasOn
    }

    private fun bindClickListeners() {
        binding.quickActionWeather.setOnClickListener {
            if (!FeatureFlagsStore.isEnabled(FeatureResorts.JAHORINA, FeatureIds.WEATHER)) return@setOnClickListener
            handleMonetizedNavigation(AdsScreens.WEATHER) {
                findNavController().navigate(
                    com.neoapps.skijahorina.NavigationGraphDirections.actionWeatherInfo()
                )
            }
        }

        binding.quickActionLifts.setOnClickListener { openLifts() }
        binding.hubLiftsCard.setOnClickListener { openLifts() }
        binding.hubLiftsSeeAll.setOnClickListener { openLifts() }

        binding.quickActionWebcams.setOnClickListener { openCameras() }
        binding.hubWebcamsCard.setOnClickListener { openCameras() }
        binding.hubWebcamsSeeAll.setOnClickListener { openCameras() }

        binding.quickActionMap.setOnClickListener {
            handleMonetizedNavigation(AdsScreens.MAP) {
                findNavController().navigate(
                    com.neoapps.skijahorina.NavigationGraphDirections.actionSkiMap()
                )
            }
        }
        binding.quickActionUsefulInfo.setOnClickListener {
            handleMonetizedNavigation(AdsScreens.USEFUL_INFO) {
                findNavController().navigate(
                    com.neoapps.skijahorina.NavigationGraphDirections.actionUsefulInformation()
                )
            }
        }

        binding.hubApartmentsCard.setOnClickListener {
            handleMonetizedNavigation(AdsScreens.APARTMENTS) {
                findNavController().navigate(
                    com.neoapps.skijahorina.NavigationGraphDirections.actionPropertyDetails()
                )
            }
        }
    }

    private fun openLifts() {
        if (!FeatureFlagsStore.isEnabled(FeatureResorts.JAHORINA, FeatureIds.LIFTS)) return
        handleMonetizedNavigation(AdsScreens.LIFTS) {
            findNavController().navigate(
                com.neoapps.skijahorina.NavigationGraphDirections.actionLiftInfo()
            )
        }
    }

    private fun openCameras() {
        if (!FeatureFlagsStore.isEnabled(FeatureResorts.JAHORINA, FeatureIds.CAMERAS)) return
        handleMonetizedNavigation(AdsScreens.CAMERAS) {
            findNavController().navigate(
                com.neoapps.skijahorina.NavigationGraphDirections.actionCamera()
            )
        }
    }

    override fun onDestroyView() {
        interstitialAdManager?.release()
        interstitialAdManager = null
        bindingProp?.hubWebcamPreview?.let { Glide.with(it).clear(it) }
        bindingProp = null
        super.onDestroyView()
    }

    private fun handleMonetizedNavigation(screenId: String, navigate: () -> Unit) {
        val go = {
            try {
                if (isAdded) navigate()
            } catch (e: Exception) {
                AppAnalytics.recordException(e, "navigation_failed_$screenId")
            }
        }

        try {
            val clicks = AdClickStore.increment(screenId)
            if (AdsPolicyStore.shouldShowAd(screenId, clicks)) {
                val activity = activity
                if (activity == null || activity.isFinishing) {
                    go()
                    return
                }
                val shown = interstitialAdManager?.show(activity) {
                    view?.post { go() } ?: go()
                } == true
                if (shown) {
                    AdClickStore.reset(screenId)
                    AppAnalytics.logAdShown(screenId)
                } else {
                    go()
                }
            } else {
                go()
            }
        } catch (e: Exception) {
            AppAnalytics.recordException(e, "monetized_nav_failed_$screenId")
            go()
        }
    }
}
