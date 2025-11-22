package com.example.autocare

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout // LinearLayout import කරන්න
import kotlin.jvm.java

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [HomeFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class HomeFragment : Fragment() {
    // ... (param1, param2 declarations) ...
    private var param1: String? = null
    private var param2: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    // 🔴 onViewCreated තුළදී Click Listener එක එකතු කරයි
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. findMechanicCard එකට reference එක ලබා ගැනීම
        val findMechanicCard: LinearLayout = view.findViewById(R.id.findMechanicCard)

        // 2. Click Listener එක සකස් කිරීම
        findMechanicCard.setOnClickListener {
            // 3. FindMechanicActivity විවෘත කිරීමට Intent එක භාවිතා කිරීම
            val intent = Intent(requireContext(), FindMechanicActivity::class.java)
            startActivity(intent)
        }

        // ඔබට අවශ්‍ය නම්, මෙහිදී වෙනත් Card වලටද Click Listener එකතු කළ හැකියි
        // val messagesCard: LinearLayout = view.findViewById(R.id.messagesCard)
        // messagesCard.setOnClickListener { /* Messages Activity වෙත යන්න */ }
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment HomeFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            HomeFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}