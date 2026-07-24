package com.neoapps.skijahorina.main



import android.content.Context

import android.graphics.drawable.ColorDrawable

import android.os.Bundle

import android.view.Menu

import android.view.MenuInflater

import android.view.MenuItem

import android.view.View

import androidx.appcompat.app.AppCompatActivity

import androidx.appcompat.app.AppCompatDelegate

import androidx.appcompat.app.ViewPumpAppCompatDelegate

import androidx.core.content.ContextCompat

import androidx.core.view.MenuHost

import androidx.core.view.MenuProvider

import androidx.lifecycle.Lifecycle

import androidx.navigation.NavController

import androidx.navigation.fragment.NavHostFragment

import androidx.navigation.ui.AppBarConfiguration

import androidx.navigation.ui.NavigationUI

import com.google.android.gms.ads.MobileAds

import com.google.android.play.core.appupdate.AppUpdateManager

import com.google.android.play.core.appupdate.AppUpdateManagerFactory

import com.google.android.play.core.appupdate.AppUpdateOptions

import com.google.android.play.core.install.model.AppUpdateType

import com.neoapps.skijahorina.NavigationGraphDirections

import com.neoapps.skijahorina.R

import com.neoapps.skijahorina.common.InputMethodManagerLeakFix
import com.neoapps.skijahorina.common.PreferenceProvider

import com.neoapps.skijahorina.databinding.ActivityMainBinding

import dev.b3nedikt.app_locale.AppLocale



class MainActivity : AppCompatActivity(), MenuProvider {



    lateinit var binding: ActivityMainBinding
        private set

    internal fun isBindingReady(): Boolean = ::binding.isInitialized



    private lateinit var navController: NavController



    private val topLevelFragments = setOf(

        R.id.skiCenterDetailsFragment

    )



    private val destinationChangedListener =

        NavController.OnDestinationChangedListener { _, destination, _ ->

            if (!isBindingReady()) return@OnDestinationChangedListener

            applyToolbarStyle(destination.id)

        }



    private val appCompatDelegate: AppCompatDelegate by lazy {

        ViewPumpAppCompatDelegate(

            baseDelegate = super.getDelegate(),

            baseContext = this,

            wrapContext = AppLocale::wrap

        )

    }



    val appUpdateManager: AppUpdateManager by lazy {

        AppUpdateManagerFactory.create(this)

    }



    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)



        val menuHost: MenuHost = this

        menuHost.addMenuProvider(this, this, Lifecycle.State.RESUMED)

        binding = ActivityMainBinding.inflate(layoutInflater)

        setContentView(binding.root)



        val navHostFragment = supportFragmentManager

            .findFragmentById(R.id.mainNavFragment) as NavHostFragment

        navController = navHostFragment.navController



        setupNavigationDrawer()

        hideToolbarTitle()

        MobileAds.initialize(applicationContext) { }

        checkForUpdates()

    }



    fun checkForUpdates() {
        val appUpdateInfoTask = appUpdateManager.appUpdateInfo

        appUpdateInfoTask.addOnSuccessListener { appUpdateInfo ->
            if (isFinishing || isDestroyed) return@addOnSuccessListener
            if (appUpdateInfo.updateAvailability() == com.google.android.play.core.install.model.UpdateAvailability.UPDATE_AVAILABLE
                && appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)
            ) {
                startImmediateUpdate(appUpdateInfo)
            }
        }
    }



    private fun startImmediateUpdate(appUpdateInfo: com.google.android.play.core.appupdate.AppUpdateInfo) {

        appUpdateManager.startUpdateFlowForResult(

            appUpdateInfo,

            this,

            AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build(),

            REQUEST_CODE_UPDATE

        )

    }



    private fun setupNavigationDrawer() {

        setSupportActionBar(binding.toolbar)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        supportActionBar?.setDisplayShowHomeEnabled(true)



        val appBarConfiguration = AppBarConfiguration(topLevelFragments)

        binding.toolbar.setNavigationOnClickListener {

            NavigationUI.navigateUp(navController, appBarConfiguration) || super.onSupportNavigateUp()

        }



        navController.removeOnDestinationChangedListener(destinationChangedListener)

        navController.addOnDestinationChangedListener(destinationChangedListener)

        applyToolbarStyle(navController.currentDestination?.id ?: R.id.skiCenterDetailsFragment)
    }



    private fun applyToolbarStyle(destinationId: Int) {
        if (!isBindingReady()) return

        val hubScreen = destinationId == R.id.skiCenterDetailsFragment
        val liftsScreen = destinationId == R.id.liftInfoFragment
        val navy = ContextCompat.getColor(this, R.color.alpineNavy)

        supportActionBar?.setDisplayHomeAsUpEnabled(!hubScreen)

        binding.toolbar.background = ColorDrawable(
            if (hubScreen) android.graphics.Color.TRANSPARENT else navy
        )

        val searchView = toolbarSearchView()
        if (liftsScreen) {
            searchView?.visibility = View.VISIBLE
        } else {
            searchView?.setQuery("", false)
            searchView?.setOnQueryTextListener(null)
            searchView?.visibility = View.GONE
        }
    }



    override fun onResume() {

        super.onResume()

        supportActionBar?.title = ""

    }



    override fun onStop() {
        if (isChangingConfigurations || isFinishing) {
            InputMethodManagerLeakFix.clearForActivity(this)
        }
        super.onStop()
    }

    override fun onDestroy() {

        InputMethodManagerLeakFix.clearForActivity(this)

        if (isBindingReady()) {
            toolbarSearchView()?.clearFocus()
            toolbarSearchView()?.setQuery("", false)
            toolbarSearchView()?.setOnQueryTextListener(null)
            binding.toolbar.clearFocus()
            binding.root.clearFocus()
            binding.toolbar.setNavigationOnClickListener(null)
        }

        if (::navController.isInitialized) {

            navController.removeOnDestinationChangedListener(destinationChangedListener)

        }

        super.onDestroy()

    }



    override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {

        menuInflater.inflate(R.menu.settings_menu, menu)

        val item = menu.findItem(R.id.action_settings)



        item.setOnMenuItemClickListener { menuItem ->

            when (menuItem.itemId) {

                R.id.action_settings -> {

                    val currentDestination = navController.currentDestination

                    if (currentDestination?.id == R.id.settingsFragment) {

                        false

                    } else {

                        navController.navigate(NavigationGraphDirections.actionGlobalSettingsFragment())

                        true

                    }

                }

                else -> false

            }

        }

    }



    override fun onMenuItemSelected(menuItem: MenuItem): Boolean {

        val currentDestination = navController.currentDestination

        return when (menuItem.itemId) {

            R.id.action_settings -> {

                if (currentDestination?.id == R.id.settingsFragment) {

                    false

                } else {

                    navController.navigate(NavigationGraphDirections.actionGlobalSettingsFragment())

                    true

                }

            }

            else -> false

        }

    }



    override fun attachBaseContext(newBase: Context) {

        super.attachBaseContext(newBase)

    }



    override fun getDelegate(): AppCompatDelegate {

        return appCompatDelegate

    }



    companion object {

        private const val REQUEST_CODE_UPDATE = 123

    }

}

