package com.temisnote.ui.dashboard

import android.os.Bundle
import android.view.*
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.temisnote.R
import com.temisnote.data.local.entity.Document
import com.temisnote.data.local.entity.DocumentType
import com.temisnote.databinding.FragmentDashboardBinding
import com.temisnote.ui.viewmodel.DashboardViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class DashboardFragment : Fragment() {
    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DashboardViewModel by viewModels()
    private lateinit var adapter: DocumentAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupUI()
        observeData()
    }
    
    private fun setupUI() {
        adapter = DocumentAdapter(requireContext()) { document -> onDocumentClick(document) }
        binding.recyclerView.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.recyclerView.adapter = adapter
        
        binding.fabNew.setOnClickListener { showNewDocumentDialog() }
        
        // Setup toolbar menu
        binding.toolbar.inflateMenu(R.menu.dashboard_menu)
        binding.toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_search -> {
                    showSearchDialog()
                    true
                }
                R.id.action_settings -> {
                    findNavController().navigate(R.id.action_dashboard_to_settings)
                    true
                }
                else -> false
            }
        }
    }
    
    private fun observeData() {
        viewModel.documents.observe(viewLifecycleOwner) { docs ->
            adapter.submitList(docs)
            binding.emptyState.visibility = if (docs.isEmpty()) View.VISIBLE else View.GONE
        }
    }
    
    private fun showNewDocumentDialog() {
        val options = arrayOf("New Note", "New Spreadsheet", "New Document", "New Accounting Sheet")
        AlertDialog.Builder(requireContext())
            .setTitle("Create New")
            .setItems(options) { _, which ->
                val type = when (which) {
                    0 -> DocumentType.NOTE
                    1 -> DocumentType.SPREADSHEET
                    2 -> DocumentType.DOCUMENT
                    3 -> DocumentType.ACCOUNTING
                    else -> DocumentType.NOTE
                }
                val input = EditText(requireContext())
                input.hint = "Title"
                AlertDialog.Builder(requireContext())
                    .setTitle("Document Title")
                    .setView(input)
                    .setPositiveButton("Create") { _, _ ->
                        val title = input.text.toString().ifEmpty { "Untitled" }
                        lifecycleScope.launch {
                            val doc = viewModel.createDocument(title, type)
                            navigateToEditor(doc.id)
                        }
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
            .show()
    }
    
    private fun onDocumentClick(document: Document) {
        viewModel.updateLastOpened(document.id)
        navigateToEditor(document.id)
    }
    
    private fun navigateToEditor(documentId: String) {
        val action = DashboardFragmentDirections.actionDashboardToDocumentEditor(documentId)
        findNavController().navigate(action)
    }
    
    private fun showSearchDialog() {
        val input = EditText(requireContext())
        input.hint = "Search..."
        AlertDialog.Builder(requireContext())
            .setTitle("Search Documents")
            .setView(input)
            .setPositiveButton("Search") { _, _ ->
                viewModel.search(input.text.toString())
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}