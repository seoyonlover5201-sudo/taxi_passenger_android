package kr.co.telecons.taxi_passenger_android

import android.app.Activity
import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.os.Handler
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import kr.co.telecons.mapsdk.MapSDK
import kr.co.telecons.taxi_passenger_android.ScenarioActivity.Companion.EXTRA_START_POI_LATITUDE
import kr.co.telecons.taxi_passenger_android.ScenarioActivity.Companion.EXTRA_START_POI_LONGITUDE
import kr.co.telecons.taxi_passenger_android.ScenarioActivity.Companion.EXTRA_START_POI_NAME
import kr.co.telecons.taxi_passenger_android.databinding.ActivitySearchBinding

class SearchActivity: AppCompatActivity() {
    private lateinit var binding: ActivitySearchBinding
    private var watcher: TextWatcher? = null
    private var keywordResultAdapter : SearchKeywordResultAdapter? = null
    var resultKeywordResultList = mutableListOf<PoiModel>()
    var searchKeywordFragmentHandler: Handler? = null

    companion object {
        const val EXTRA_KEY_POI_MODEL = "poiModel"

        var instance : (() -> SearchActivity?)? = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("Sample_App_User", "onNewIntent()")
        binding = ActivitySearchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        instance = { this }

        this.onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                binding.btnBack.performClick()
            }
        })

        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        handleIntent(intent)

        initWidgets()
    }

    override fun onStart() {
        super.onStart()
        binding.etDest.apply {
            if(!this.hasFocus()) {
                this.requestFocus()
            }
            if(this.text != "".toEditable()) {
                this.text = this.text
                this.setSelection(this.text.length)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        watcher?.let {
            binding.etDest.removeTextChangedListener(it)
        }
        instance = { null }
    }

    private fun handleIntent(intent: Intent?) {
        intent?.let {
            val startPoiName = it.getStringExtra(EXTRA_START_POI_NAME)
            binding.tvStart.text = startPoiName
            binding.etDest.typeface = Typeface.DEFAULT
        }
    }

    private fun initWidgets() {
        binding.btnBack.setOnClickListener {
            Intent(this, ScenarioActivity::class.java).apply {
                putExtra(ScenarioActivity.EXTRA_VIEW_TYPE, ViewType.StartPosition.name)
                putExtra(EXTRA_START_POI_LATITUDE, intent.getDoubleExtra(EXTRA_START_POI_LATITUDE, 0.0))
                putExtra(EXTRA_START_POI_LONGITUDE, intent.getDoubleExtra(EXTRA_START_POI_LONGITUDE, 0.0))
                startActivity(this)
                overridePendingTransition(R.anim.right_to_left, R.anim.left_to_right)

                finish()
            }
        }

        binding.btnClearKeyword.setOnClickListener {
            binding.etDest.apply {
                text.clear()
                requestFocus()
            }
        }

        binding.btnSearchKeyword.setOnClickListener {
            if(!binding.btnSearchKeyword.isClickable) {
                return@setOnClickListener
            }

            if(resultKeywordResultList.isNotEmpty()) {
                resultKeywordResultList.clear()
            }
            binding.btnSearchKeyword.isClickable = false
            MapSDK.getInstance().searchPoiInfo(
                aSearchKeyword = binding.etDest.text.toString(),
                aCenterLon = intent.getDoubleExtra(EXTRA_START_POI_LONGITUDE, 0.0),
                aCenterLat = intent.getDoubleExtra(EXTRA_START_POI_LATITUDE, 0.0)
            ) {
                it?.searchPoiInfo?.pois?.poi?.apply {
                    this.forEach {
                        resultKeywordResultList.add(PoiModel(name = it.name ?: "이름 없음", address = it.addr ?: "", latitude = it.noorLat ?: 0.0, longitude = it.noorLon ?: 0.0))
                    }

                    runOnUiThread {
                        if(keywordResultAdapter == null) {
                            setSearchResultList()
                        }else{
                            binding.rvSearchKeywordResult.visibility = View.VISIBLE
                        }

                        keywordResultAdapter?.setKeyword(binding.etDest.text.toString().trim())
                    }
                } ?: run {
                    binding.etDest.requestFocus()
                }
            }
        }

        binding.etDest.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                binding.btnSearchKeyword.performClick()
                true
            } else {
                false
            }
        }

        watcher = object : TextWatcher {
            override fun afterTextChanged(p0: Editable?) {
                //LogUtil.d("afterTextChanged!")
            }

            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                //LogUtil.d("beforeTextChanged!")
            }

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                Log.d("Sample_App_User", "onTextChanged() [p0= $p0]")
                if(!binding.btnSearchKeyword.isClickable) {
                    binding.btnSearchKeyword.isClickable = true
                }
                val buttonsVisibility = if(p0.isNullOrEmpty()) {
                    View.GONE
                } else {
                    View.VISIBLE
                }
                binding.btnClearKeyword.visibility = buttonsVisibility
                binding.btnSearchKeyword.visibility = buttonsVisibility
            }
        }

        watcher?.let {
            binding.etDest.addTextChangedListener(it)
        }
    }

    private fun setSearchResultList() {
        keywordResultAdapter = SearchKeywordResultAdapter(resultKeywordResultList)

        keywordResultAdapter?.setOnItemClickListener(object :
            SearchKeywordResultAdapter.OnItemClickListener {
            override fun onItemClick(v: View?, position: Int) {
                hideKeyboard()

                Intent(this@SearchActivity, ScenarioActivity::class.java).apply {
                    putExtra(ScenarioActivity.EXTRA_VIEW_TYPE, ViewType.DestPosition.name)
                    putExtra(EXTRA_START_POI_NAME, binding.tvStart.text)
                    putExtra(EXTRA_START_POI_LATITUDE, intent.getDoubleExtra(EXTRA_START_POI_LATITUDE, 0.0))
                    putExtra(EXTRA_START_POI_LONGITUDE, intent.getDoubleExtra(EXTRA_START_POI_LONGITUDE, 0.0))
                    putExtra(EXTRA_KEY_POI_MODEL, Gson().toJson(resultKeywordResultList[position]))
                    startActivity(this)
                    overridePendingTransition(R.anim.enter, R.anim.exit)
                }
            }
        })

        binding.rvSearchKeywordResult.apply {
            val itemDecoration = DividerItemDecoration(this.context, LinearLayoutManager.VERTICAL)
            val dividerDrawable = ContextCompat.getDrawable(this.context, R.drawable.recyclerview_divider_line)
            dividerDrawable?.let {
                itemDecoration.setDrawable(it)
                this.addItemDecoration(itemDecoration)
            }

            this.addOnItemTouchListener(object : RecyclerView.OnItemTouchListener {
                override fun onInterceptTouchEvent(rv: RecyclerView, e: MotionEvent): Boolean {
                    when(e.action) {
                        MotionEvent.ACTION_DOWN -> {
                            searchKeywordFragmentHandler?.postDelayed({
                                hideKeyboard()
                            }, 50)
                        }
                    }
                    return false
                }
                override fun onTouchEvent(rv: RecyclerView, e: MotionEvent) {}
                override fun onRequestDisallowInterceptTouchEvent(disallowIntercept: Boolean) {}
            })
            this.adapter = keywordResultAdapter
            this.layoutManager = LinearLayoutManager(context)
        }

        binding.rvSearchKeywordResult.visibility = View.VISIBLE

    }

    /**
     * 키보드 visible 함수.
     */
    fun showKeyboard() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.showSoftInput(binding.root, InputMethodManager.SHOW_IMPLICIT)
    }

    private fun hideKeyboard() {
        val imm: InputMethodManager = getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(binding.root.windowToken, 0)
    }

    private fun String.toEditable(): Editable = Editable.Factory.getInstance().newEditable(this)
}