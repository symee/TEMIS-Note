package com.temisnote.ui.editor

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.temisnote.data.local.entity.DocumentType
import com.temisnote.databinding.FragmentDocumentEditorBinding
import com.temisnote.engine.spreadsheet.SpreadsheetView
import com.temisnote.ui.viewmodel.DocumentEditorViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DocumentEditorFragment : Fragment() {
    private var _binding: FragmentDocumentEditorBinding? = null
    private val binding get() = _binding!!
    private val args: DocumentEditorFragmentArgs by navArgs()
    private val viewModel: DocumentEditorViewModel by viewModels()
    
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDocumentEditorBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.loadDocument(args.documentId)
        setupUI()
        observeViewModel()
    }
    
    private fun setupUI() {
        binding.toolbar.setNavigationOnClickListener { requireActivity().onBackPressed() }
        binding.btnSave.setOnClickListener { viewModel.saveDocument() }
        binding.btnExport.setOnClickListener { showExportDialog() }
        binding.btnFormat.setOnClickListener { showFormatDialog() }
        binding.btnUndo.setOnClickListener { viewModel.undo() }
        binding.btnRedo.setOnClickListener { viewModel.redo() }
    }
    
    private fun observeViewModel() {
        viewModel.document.observe(viewLifecycleOwner) { doc ->
            doc?.let {
                binding.toolbar.title = it.title
                if (it.type == DocumentType.SPREADSHEET || it.type == DocumentType.ACCOUNTING) {
                    setupSpreadsheet()
                } else {
                    setupRichText()
                }
            }
        }
    }
    
    private fun setupRichText() {
        if (binding.editorContainer.childCount == 0) {
            val editor = RichTextEditorView(requireContext())
            editor.layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            binding.editorContainer.addView(editor)
            viewModel.attachRichTextEditor(editor)
        }
    }
    
    private fun setupSpreadsheet() {
        if (binding.editorContainer.childCount == 0) {
            val spreadsheet = SpreadsheetView(requireContext())
            spreadsheet.layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            binding.editorContainer.addView(spreadsheet)
            viewModel.attachSpreadsheet(spreadsheet)
        }
    }
    
    private fun showExportDialog() {
        val options = arrayOf("Export as DOCX", "Export as PDF", "Export as XLSX")
        AlertDialog.Builder(requireContext())
            .setTitle("Export Document")
            .setItems(options) { _, which ->
                viewModel.exportDocument(which)
            }
            .show()
    }
    
    private fun showFormatDialog() {
        // Formatting options could be implemented here
    }
    
    override fun onPause() {
        super.onPause()
        viewModel.saveDocument()
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        viewModel.detachEditor()
        _binding = null
    }
}