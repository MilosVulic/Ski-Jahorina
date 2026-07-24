package com.neoapps.skijahorina.features.settings

import android.app.Dialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.CompoundButton
import android.widget.RadioButton
import android.widget.RadioGroup
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.neoapps.skijahorina.NavigationGraphDirections
import com.neoapps.skijahorina.R
import com.neoapps.skijahorina.common.AppAnalytics
import com.neoapps.skijahorina.common.InputMethodManagerLeakFix
import com.neoapps.skijahorina.common.PreferenceProvider
import com.neoapps.skijahorina.databinding.FragmentSettingsBinding
import com.neoapps.skijahorina.main.MainActivity
import com.neoapps.skijahorina.main.showToolbarTitle
import de.hdodenhof.circleimageview.CircleImageView
import dev.b3nedikt.app_locale.AppLocale
import dev.b3nedikt.reword.Reword
import java.util.Locale

class SettingsFragment : Fragment() {

    private var bindingProp: FragmentSettingsBinding? = null
    private val binding get() = bindingProp!!
    private var clickedLanguageChange = false
    private var languageDialog: Dialog? = null

    private val themeSwitchListener = CompoundButton.OnCheckedChangeListener { _, isChecked ->
        applyThemeChange(isChecked)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        bindingProp = FragmentSettingsBinding.inflate(inflater, container, false)
        AppAnalytics.logFeatureOpened(AppAnalytics.Feature.SETTINGS)

        bindThemeSwitchUi()

        binding.changeApplicationLanguage.setOnClickListener {
            val dialogLanguage = createLanguageDialog() ?: return@setOnClickListener
            clickedLanguageChange = false
            AppLocale.desiredLocale = Locale(PreferenceProvider.language)
            Reword.reword(dialogLanguage.findViewById(R.id.languageDialogConstraint))
            dialogLanguage.show()
        }

        binding.about.setOnClickListener {
            findNavController().navigate(NavigationGraphDirections.actionAbout())
        }

        binding.helpCenter.setOnClickListener {
            findNavController().navigate(NavigationGraphDirections.actionHelpCenter())
        }

        binding.termsAndConditions.setOnClickListener {
            val uri = Uri.parse(
                "https://doc-hosting.flycricket.io/ski-jahorina-terms-conditions/1b54b0c6-e379-4b78-8344-3d7832412fb0/terms"
            )
            startActivity(Intent(Intent.ACTION_VIEW, uri))
        }

        binding.rate.setOnClickListener {
            try {
                startActivity(
                    Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("market://details?id=${requireContext().packageName}")
                    )
                )
            } catch (_: ActivityNotFoundException) {
                startActivity(
                    Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("http://play.google.com/store/apps/details?id=${requireContext().packageName}")
                    )
                )
            }
        }

        return binding.root
    }

    override fun onResume() {
        super.onResume()
        (activity as? MainActivity)?.showToolbarTitle(getString(R.string.settings))
        bindThemeSwitchUi()
    }

    override fun onPause() {
        if (requireActivity().isChangingConfigurations) {
            dismissLanguageDialog()
            bindingProp?.switchDarkLightTheme?.setOnCheckedChangeListener(null)
            InputMethodManagerLeakFix.clearForActivity(requireActivity())
        }
        super.onPause()
    }

    private fun applyThemeChange(isChecked: Boolean) {
        if (!isAdded) return
        if (PreferenceProvider.darkMode == isChecked) return

        val activity = requireActivity()

        dismissLanguageDialog()
        bindingProp?.switchDarkLightTheme?.setOnCheckedChangeListener(null)
        bindingProp?.switchDarkLightTheme?.clearFocus()
        bindingProp?.root?.let { root ->
            root.clearFocus()
            root.isFocusableInTouchMode = true
            root.requestFocus()
        }
        InputMethodManagerLeakFix.clearForActivity(activity)

        PreferenceProvider.darkMode = isChecked
        AppAnalytics.logThemeChanged(isChecked)

        val nightMode = if (isChecked) {
            AppCompatDelegate.MODE_NIGHT_YES
        } else {
            AppCompatDelegate.MODE_NIGHT_NO
        }
        if (AppCompatDelegate.getDefaultNightMode() == nightMode) return

        val applyNightMode = Runnable {
            if (!isAdded) return@Runnable
            InputMethodManagerLeakFix.clearForActivity(activity)
            AppCompatDelegate.setDefaultNightMode(nightMode)
        }
        activity.window?.decorView?.post(applyNightMode) ?: applyNightMode.run()
    }

    private fun bindThemeSwitchUi() {
        val currentBinding = bindingProp ?: return
        currentBinding.switchDarkLightTheme.setOnCheckedChangeListener(null)
        currentBinding.switchDarkLightTheme.isChecked = PreferenceProvider.darkMode
        currentBinding.switchDarkLightTheme.setOnCheckedChangeListener(themeSwitchListener)
        currentBinding.imageViewTheme.setImageResource(
            if (PreferenceProvider.darkMode) R.drawable.ic_dark_mode else R.drawable.ic_light_mode
        )
    }

    private fun createLanguageDialog(): Dialog? {
        val hostActivity = activity ?: return null

        languageDialog?.dismiss()

        val dialog = Dialog(hostActivity)
        languageDialog = dialog
        dialog.setCancelable(true)
        dialog.requestWindowFeature(Window.FEATURE_CONTEXT_MENU)
        dialog.setContentView(R.layout.dialog_language_choose)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.setOnDismissListener {
            if (languageDialog === dialog) {
                languageDialog = null
            }
        }

        val radioGroupEnglish = dialog.findViewById<RadioGroup>(R.id.radioEnglish)
        val radioGroupSerbian = dialog.findViewById<RadioGroup>(R.id.radioSerbian)
        val radioGroupRussian = dialog.findViewById<RadioGroup>(R.id.radioRussian)
        val radioGroupGerman = dialog.findViewById<RadioGroup>(R.id.radioGerman)

        val radioButtonEnglish = dialog.findViewById<RadioButton>(R.id.radioButtonEnglish)
        val radioButtonSerbian = dialog.findViewById<RadioButton>(R.id.radioButtonSerbian)
        val radioButtonRussian = dialog.findViewById<RadioButton>(R.id.radioButtonRussian)
        val radioButtonGerman = dialog.findViewById<RadioButton>(R.id.radioButtonGerman)

        val imageViewCircleCloseDialog =
            dialog.findViewById<CircleImageView>(R.id.imageViewCircleCloseDialog)

        when (PreferenceProvider.language) {
            "en" -> radioGroupEnglish?.check(R.id.radioButtonEnglish)
            "bs" -> radioGroupSerbian?.check(R.id.radioButtonSerbian)
            "ru" -> radioGroupRussian?.check(R.id.radioButtonRussian)
            "de" -> radioGroupGerman?.check(R.id.radioButtonGerman)
        }

        radioGroupEnglish?.setOnCheckedChangeListener { _, _ ->
            PreferenceProvider.language = "en"
            AppAnalytics.logLanguageChanged("en")
            clickedLanguageChange = false
            when {
                radioButtonSerbian?.isChecked == true -> {
                    radioGroupSerbian?.clearCheck()
                    radioGroupEnglish?.check(R.id.radioButtonEnglish)
                    clickedLanguageChange = true
                }
                radioButtonRussian?.isChecked == true -> {
                    radioGroupRussian?.clearCheck()
                    radioGroupEnglish?.check(R.id.radioButtonEnglish)
                    clickedLanguageChange = true
                }
                radioButtonGerman?.isChecked == true -> {
                    radioGroupGerman?.clearCheck()
                    radioGroupEnglish?.check(R.id.radioButtonEnglish)
                    clickedLanguageChange = true
                }
            }
            if (!clickedLanguageChange) {
                applyLanguageAndDismiss(dialog)
            }
        }

        radioGroupSerbian?.setOnCheckedChangeListener { _, _ ->
            PreferenceProvider.language = "bs"
            AppAnalytics.logLanguageChanged("bs")
            clickedLanguageChange = false
            when {
                radioButtonEnglish?.isChecked == true -> {
                    radioGroupEnglish?.clearCheck()
                    radioGroupSerbian?.check(R.id.radioButtonSerbian)
                    clickedLanguageChange = true
                }
                radioButtonRussian?.isChecked == true -> {
                    radioGroupRussian?.clearCheck()
                    radioGroupSerbian?.check(R.id.radioButtonSerbian)
                    clickedLanguageChange = true
                }
                radioButtonGerman?.isChecked == true -> {
                    radioGroupGerman?.clearCheck()
                    radioGroupSerbian?.check(R.id.radioButtonSerbian)
                    clickedLanguageChange = true
                }
            }
            if (!clickedLanguageChange) {
                applyLanguageAndDismiss(dialog)
            }
        }

        radioGroupRussian?.setOnCheckedChangeListener { _, _ ->
            PreferenceProvider.language = "ru"
            AppAnalytics.logLanguageChanged("ru")
            clickedLanguageChange = false
            when {
                radioButtonEnglish?.isChecked == true -> {
                    radioGroupEnglish?.clearCheck()
                    radioGroupRussian?.check(R.id.radioButtonRussian)
                    clickedLanguageChange = true
                }
                radioButtonSerbian?.isChecked == true -> {
                    radioGroupSerbian?.clearCheck()
                    radioGroupRussian?.check(R.id.radioButtonRussian)
                    clickedLanguageChange = true
                }
                radioButtonGerman?.isChecked == true -> {
                    radioGroupGerman?.clearCheck()
                    radioGroupRussian?.check(R.id.radioButtonRussian)
                    clickedLanguageChange = true
                }
            }
            if (!clickedLanguageChange) {
                applyLanguageAndDismiss(dialog)
            }
        }

        radioGroupGerman?.setOnCheckedChangeListener { _, _ ->
            PreferenceProvider.language = "de"
            AppAnalytics.logLanguageChanged("de")
            clickedLanguageChange = false
            when {
                radioButtonEnglish?.isChecked == true -> {
                    radioGroupEnglish?.clearCheck()
                    radioGroupGerman?.check(R.id.radioButtonGerman)
                    clickedLanguageChange = true
                }
                radioButtonSerbian?.isChecked == true -> {
                    radioGroupSerbian?.clearCheck()
                    radioGroupGerman?.check(R.id.radioButtonGerman)
                    clickedLanguageChange = true
                }
                radioButtonRussian?.isChecked == true -> {
                    radioGroupRussian?.clearCheck()
                    radioGroupGerman?.check(R.id.radioButtonGerman)
                    clickedLanguageChange = true
                }
            }
            if (!clickedLanguageChange) {
                applyLanguageAndDismiss(dialog)
            }
        }

        imageViewCircleCloseDialog?.setOnClickListener { dialog.dismiss() }
        return dialog
    }

    private fun applyLanguageAndDismiss(dialog: Dialog) {
        if (!isAdded || bindingProp == null) return
        AppLocale.desiredLocale = Locale(PreferenceProvider.language)
        Reword.reword(binding.root)
        (activity as? MainActivity)?.showToolbarTitle(getString(R.string.settings))
        dialog.dismiss()
    }

    private fun dismissLanguageDialog() {
        languageDialog?.setOnDismissListener(null)
        languageDialog?.dismiss()
        languageDialog = null
    }

    override fun onDestroyView() {
        dismissLanguageDialog()
        bindingProp?.switchDarkLightTheme?.setOnCheckedChangeListener(null)
        bindingProp = null
        super.onDestroyView()
    }
}
