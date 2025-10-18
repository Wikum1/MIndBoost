package com.example.mindboost

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup

class LogoActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_logo)
        window.decorView.postDelayed({
            startActivity(Intent(this, SplashActivity::class.java))
            finish()
        }, 1200)
    }
}

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)
        window.decorView.postDelayed({
            startActivity(Intent(this, OnboardingActivity::class.java))
            finish()
        }, 1500)
    }
}

class OnboardingActivity : AppCompatActivity() {
    private lateinit var pager: ViewPager2
    private lateinit var btnSkip: View
    private lateinit var btnNext: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding)

        pager = findViewById(R.id.onboardingPager)
        btnSkip = findViewById(R.id.btnSkip)
        btnNext = findViewById(R.id.btnNext)

        // Inflate three separate onboarding page layouts
        pager.adapter = StaticLayoutsPagerAdapter(
            listOf(
                R.layout.onboarding_page_1,
                R.layout.onboarding_page_2,
                R.layout.onboarding_page_3
            )
        )

        btnSkip.setOnClickListener { finishOnboarding() }
        btnNext.setOnClickListener {
            val lastIndex = (pager.adapter?.itemCount ?: 1) - 1
            if (pager.currentItem < lastIndex) {
                pager.currentItem = pager.currentItem + 1
            } else {
                finishOnboarding()
            }
        }
    }

    private fun finishOnboarding() {
        val prefs = getSharedPreferences("intro_prefs", MODE_PRIVATE)
        prefs.edit().putBoolean("seen_onboarding", true).apply()
        startActivity(Intent(this, SignInActivity::class.java))
        finish()
    }
}

class StaticLayoutsPagerAdapter(private val layouts: List<Int>) : RecyclerView.Adapter<StaticLayoutsPagerAdapter.VH>() {
    class VH(view: View) : RecyclerView.ViewHolder(view)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context).inflate(layouts[viewType], parent, false)
        return VH(view)
    }
    override fun getItemCount(): Int = layouts.size
    override fun onBindViewHolder(holder: VH, position: Int) {}
    override fun getItemViewType(position: Int): Int = position
}

class SignInActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_in)

        findViewById<View>(R.id.btn_sign_in).setOnClickListener {
            startActivity(Intent(this, UltraSimpleApp::class.java))
            finish()
        }
        findViewById<View>(R.id.tv_sign_up).setOnClickListener { startActivity(Intent(this, SignUpActivity::class.java)) }
    }
}

class SignUpActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_up)

        findViewById<View>(R.id.btn_sign_up).setOnClickListener {
            // After account creation, route to Sign In to log into the app
            startActivity(Intent(this, SignInActivity::class.java))
            finish()
        }
        findViewById<View>(R.id.tv_sign_in).setOnClickListener {
            startActivity(Intent(this, SignInActivity::class.java))
            finish()
        }
    }
}

class ProfileActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)
        // No explicit save button in current layout; close on back for now
        findViewById<View>(R.id.btn_sign_out)?.setOnClickListener {
            finish()
        }
    }
}


