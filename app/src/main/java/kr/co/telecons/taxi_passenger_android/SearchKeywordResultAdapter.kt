package kr.co.telecons.taxi_passenger_android

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.TextAppearanceSpan
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import kr.co.telecons.taxi_passenger_android.databinding.ItemSearchKeywordResultBinding

class SearchKeywordResultAdapter(val itemList : MutableList<PoiModel>) : RecyclerView.Adapter<SearchKeywordResultAdapter.SearchKeywordResultViewHolder>()
{
    var mListener : OnItemClickListener? = null

    var schKeyword : String? = ""

    interface OnItemClickListener {
        fun onItemClick(v: View?, position: Int)
    }

    fun setOnItemClickListener(listener: OnItemClickListener) {
        this.mListener = listener
    }

    fun setKeyword(keyword : String) {
        this.schKeyword = keyword
        this.notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SearchKeywordResultViewHolder {
        val binding = ItemSearchKeywordResultBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SearchKeywordResultViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return itemList.count()
    }

    override fun getItemViewType(position: Int): Int {
        return position
    }

    override fun onBindViewHolder(holder: SearchKeywordResultViewHolder, position: Int) {
        if(holder.adapterPosition != RecyclerView.NO_POSITION) {
            val safePosition = holder.adapterPosition
            holder.bind(safePosition)
        }
    }

    inner class SearchKeywordResultViewHolder(private val binding: ItemSearchKeywordResultBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(safePosition: Int) {
            schKeyword?.let { keyword ->
                val resultString = itemList[safePosition].name

                val spannable = SpannableStringBuilder(resultString.trim().replace(" ",""))
                highLightText(spannable, resultString, 0)
                if(keyword.trim().contains(" ") || resultString.trim().contains(" ")) {
                    resultString.forEachIndexed { index, char ->
                        if (char == ' ') {
                            spannable.insert(index, " ")
                        }
                    }
                }

                Log.d("Sample_App_User", "result $spannable")

                binding.searchResultKeywordItemTitle.text = spannable
//                binding.searchResultKeywordItemTitle.text = resultString
            } ?: run {
                binding.searchResultKeywordItemTitle.text = itemList[safePosition].name
            }

            binding.searchResultKeywordItemAddress.text = itemList[safePosition].address

            binding.root.setOnClickListener {
                mListener?.onItemClick(binding.root, safePosition)
            }
        }
    }

    private fun highLightText(spannable: Spannable, string: String, start: Int) {
        if(schKeyword != null && schKeyword != "") {
            val noSpaceKeyword = schKeyword!!.replace(" ","")
            val noSpaceResult = string.replace(" ","")
            if(KoreanUtil.isContainsHangul(schKeyword!!)) {
                Log.d("Sample_App_User", "결과가 검색어를 포함한다..")
                Log.d("Sample_App_User", "검색 키워드: 원본 ${schKeyword}, 비교 $noSpaceKeyword")
                Log.d("Sample_App_User", "검색 결과값: 원본 ${string}, 비교 $noSpaceResult")

                //검색어 포함 여부 확인
                if(noSpaceResult.contains(noSpaceKeyword)) {
                    //결과가 검색어를 포함
                    val startPos: Int = start + noSpaceResult.substring(start).lowercase()
                        .indexOf(noSpaceKeyword.lowercase())
                    if (startPos > -1) {
                        val endPos: Int = startPos + noSpaceKeyword.length
                        val highlightColor = ColorStateList(arrayOf(intArrayOf()), intArrayOf(Color.parseColor("#009dff")))
                        val highlightSpan = TextAppearanceSpan(null, Typeface.NORMAL, -1, highlightColor, null)
                        spannable.setSpan(
                            highlightSpan,
                            startPos,
                            endPos,
                            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                        )
                    }
                }else {
                    //결과가 검색어를 미포함
                    //초성 비교
                    Log.d("Sample_App_User", "결과가 검색어를 미포함한다.. 초성을 비교")
                    val keywordToJaum = KoreanUtil.getAllJaum(noSpaceKeyword)
                    val resultToJaum = KoreanUtil.getAllJaum(noSpaceResult)
                    Log.d("Sample_App_User", "검색 키워드: $keywordToJaum")
                    Log.d("Sample_App_User", "검색 결과값: $resultToJaum")

                    if(resultToJaum.contains(keywordToJaum)) {
                        val startPos: Int = start + resultToJaum.substring(start).lowercase()
                            .indexOf(keywordToJaum.lowercase())
                        if (startPos > -1) {
                            val endPos: Int = startPos + keywordToJaum.length
                            val highlightColor = ColorStateList(arrayOf(intArrayOf()), intArrayOf(Color.parseColor("#009dff")))
                            val highlightSpan = TextAppearanceSpan(null, Typeface.NORMAL, -1, highlightColor, null)
                            spannable.setSpan(
                                highlightSpan,
                                startPos,
                                endPos,
                                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                            )
                        }
                    }
                }
            }else{
                Log.d("Sample_App_User", "한글을 미포함한다.")
                val startPos: Int = start + noSpaceResult.substring(start).lowercase()
                    .indexOf(noSpaceKeyword.lowercase())
                if (startPos > -1) {
                    val endPos: Int = startPos + noSpaceKeyword.length
                    //중간 글자도 highlight 적용하고자 할 때..
                    if (noSpaceResult.substring(endPos).lowercase()
                            .contains(noSpaceKeyword.lowercase())
                    ) {
                        highLightText(spannable, string, endPos)
                    }
                    val highlightColor = ColorStateList(arrayOf(intArrayOf()), intArrayOf(Color.parseColor("#009dff")))
                    val highlightSpan = TextAppearanceSpan(null, Typeface.NORMAL, -1, highlightColor, null)
                    spannable.setSpan(
                        highlightSpan,
                        startPos,
                        endPos,
                        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                    )
                }
            }
        }
    }
}