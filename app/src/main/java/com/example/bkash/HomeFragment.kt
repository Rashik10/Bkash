package com.example.bkash

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.TextView
import android.os.Handler
import android.os.Looper
import androidx.viewpager2.widget.ViewPager2
import android.widget.LinearLayout

class HomeFragment : Fragment() {
    private lateinit var dpsImage: ImageView
    private val dpsImages = listOf(R.drawable.dps1, R.drawable.dps2)
    private var currentDpsIndex = 0
    private val dpsHandler = Handler(Looper.getMainLooper())
    private val dpsImageSwitcher = object : Runnable {
        override fun run() {
            currentDpsIndex = (currentDpsIndex + 1) % dpsImages.size
            dpsImage.setImageResource(dpsImages[currentDpsIndex])
            dpsHandler.postDelayed(this, 4000)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val balanceButton = view.findViewById<Button>(R.id.balance_button)
        var showingBalance = false
        balanceButton.setOnClickListener {
            if (showingBalance) {
                balanceButton.text = "\u09F3 Tap for Balance"
            } else {
                balanceButton.text = "\u09F3 512.18"
            }
            showingBalance = !showingBalance
        }

        // --- Dynamic Services Grid Logic ---
        data class Service(val iconRes: Int, val title: String)
        val services = listOf(
            Service(R.drawable.send_money, "Send Money"),
            Service(R.drawable.mobile_recharge, "Mobile Recharge"),
            Service(R.drawable.cash_out, "Cash Out"),
            Service(R.drawable.make_payment, "Make Payment"),
            Service(R.drawable.add_money, "Add Money"),
            Service(R.drawable.pay_bill, "Pay Bill"),
            Service(R.drawable.savings, "Savings"),
            Service(R.drawable.loans, "Loans"),
            Service(R.drawable.insurance, "Insurance"),
            Service(R.drawable.bkash_to_bank, "Bkash to Bank"),
            Service(R.drawable.education_fee, "Education Fee"),
            Service(R.drawable.micro_finance, "Micro Finance"),
            Service(R.drawable.toll, "Toll"),
            Service(R.drawable.request_money, "Request Money"),
            Service(R.drawable.remitance, "Remittance"),
            Service(R.drawable.donation, "Donation")
        )

        val servicesGrid = view.findViewById<GridLayout>(R.id.services_grid)
        val seeMoreButton = view.findViewById<Button>(R.id.btn_see_more)
        var expanded = false

        fun updateGrid() {
            servicesGrid.removeAllViews()
            val count = if (expanded) services.size else 8
            val columnCount = 4
            servicesGrid.columnCount = columnCount
            servicesGrid.rowCount = if (expanded) 4 else 2
            for (i in 0 until count) {
                val item = services[i]
                val itemView = layoutInflater.inflate(R.layout.item_service, servicesGrid, false)
                val icon = itemView.findViewById<ImageView>(R.id.service_icon)
                val title = itemView.findViewById<TextView>(R.id.service_title)
                icon.setImageResource(item.iconRes)
                title.text = item.title
                // Reduce text size for better fit
                title.textSize = 12f
                // Set layout params to keep grid position fixed
                val params = GridLayout.LayoutParams()
                params.columnSpec = GridLayout.spec(i % columnCount, 1f)
                params.rowSpec = GridLayout.spec(i / columnCount, 1f)
                params.width = 0
                params.height = ViewGroup.LayoutParams.WRAP_CONTENT
                params.setMargins(0, 0, 0, 0)
                itemView.layoutParams = params
                servicesGrid.addView(itemView)
            }
            if (expanded) {
                seeMoreButton.text = "Close"
                seeMoreButton.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_arrow_up, 0)
            } else {
                seeMoreButton.text = "See More"
                seeMoreButton.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_arrow_down, 0)
            }
        }

        updateGrid()

        seeMoreButton.setOnClickListener {
            expanded = !expanded
            updateGrid()
        }

        // --- Advertisement Slider Logic ---
        val advertiseSlider = view.findViewById<ViewPager2>(R.id.advertise_slider)
        val advertiseIndicator = view.findViewById<LinearLayout>(R.id.advertise_indicator)
        val advertiseImages = listOf(
            R.drawable.advertise1,
            R.drawable.advertise2,
            R.drawable.advertise3,
            R.drawable.advertise4,
            R.drawable.advertise5
        )
        val sliderAdapter = AdvertiseSliderAdapter(advertiseImages)
        advertiseSlider.adapter = sliderAdapter

        fun setupIndicatorDots(count: Int) {
            advertiseIndicator.removeAllViews()
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.setMargins(8, 0, 8, 0)
            for (i in 0 until count) {
                val dot = ImageView(requireContext())
                dot.setImageResource(R.drawable.indicator_inactive_dot)
                dot.layoutParams = params
                advertiseIndicator.addView(dot)
            }
        }

        fun setCurrentIndicator(index: Int) {
            val childCount = advertiseIndicator.childCount
            for (i in 0 until childCount) {
                val imageView = advertiseIndicator.getChildAt(i) as ImageView
                if (i == index) {
                    imageView.setImageResource(R.drawable.indicator_active_dot)
                } else {
                    imageView.setImageResource(R.drawable.indicator_inactive_dot)
                }
            }
        }

        setupIndicatorDots(advertiseImages.size)
        setCurrentIndicator(0)

        val sliderHandler = Handler(Looper.getMainLooper())
        var currentPage = 0
        val sliderRunnable = object : Runnable {
            override fun run() {
                currentPage = (currentPage + 1) % advertiseImages.size
                advertiseSlider.setCurrentItem(currentPage, true)
                sliderHandler.postDelayed(this, 3000)
            }
        }

        advertiseSlider.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                setCurrentIndicator(position)
                currentPage = position
                sliderHandler.removeCallbacks(sliderRunnable)
                sliderHandler.postDelayed(sliderRunnable, 3000)
            }
        })
        sliderHandler.postDelayed(sliderRunnable, 3000)

        dpsImage = view.findViewById(R.id.dps_image)
        dpsHandler.postDelayed(dpsImageSwitcher, 4000)

        // --- More Services Pager Logic ---
        val moreServicesViewPager = view.findViewById<ViewPager2>(R.id.more_services_viewpager)
        val moreServicesIndicator = view.findViewById<LinearLayout>(R.id.more_services_indicator)

        // List of all service items
        val allMoreServices = listOf(
            MoreServiceItem(R.drawable.ticket_travel, "Ticket & Travel"),
            MoreServiceItem(R.drawable.recharge_plan, "Recharge Plan"),
            MoreServiceItem(R.drawable.binimoy, "BINIMOY"),
            MoreServiceItem(R.drawable.insurance_plan, "Insurance Plan"),
            MoreServiceItem(R.drawable.games, "Games"),
            MoreServiceItem(R.drawable.subscriptions, "Subscriptions"),
            MoreServiceItem(R.drawable.deen, "Deen"),
            MoreServiceItem(R.drawable.learn_investing, "Learn Investing"),
            MoreServiceItem(R.drawable.bdtax, "BDTax"),
            MoreServiceItem(R.drawable.shopping, "Shopping")
        )

        // Page 1: first 8 items
        val page1 = allMoreServices.take(8)
        // Page 2: last 2 items + 6 empty cells
        val page2 = mutableListOf<MoreServiceItem?>()
        page2.add(allMoreServices[8])
        page2.add(allMoreServices[9])
        repeat(6) { page2.add(null) }

        val pagerPages = listOf(page1, page2)
        val pagerAdapter = MoreServicesPagerAdapter(requireContext(), pagerPages)
        moreServicesViewPager.adapter = pagerAdapter

        // Indicator dots setup
        fun setupMoreServicesIndicator(count: Int) {
            moreServicesIndicator.removeAllViews()
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.setMargins(8, 0, 8, 0)
            for (i in 0 until count) {
                val dot = ImageView(requireContext())
                dot.setImageResource(R.drawable.indicator_inactive_dot)
                dot.layoutParams = params
                moreServicesIndicator.addView(dot)
            }
        }
        fun setCurrentMoreServicesIndicator(index: Int) {
            val childCount = moreServicesIndicator.childCount
            for (i in 0 until childCount) {
                val imageView = moreServicesIndicator.getChildAt(i) as ImageView
                if (i == index) {
                    imageView.setImageResource(R.drawable.indicator_active_dot)
                } else {
                    imageView.setImageResource(R.drawable.indicator_inactive_dot)
                }
            }
        }
        setupMoreServicesIndicator(pagerPages.size)
        setCurrentMoreServicesIndicator(0)
        moreServicesViewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                setCurrentMoreServicesIndicator(position)
            }
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        dpsHandler.removeCallbacks(dpsImageSwitcher)
    }
}
