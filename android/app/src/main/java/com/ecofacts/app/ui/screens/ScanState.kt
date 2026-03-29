package com.ecofacts.app.ui.screens

import com.ecofacts.app.data.model.WasteAnalysisResult

/**
 * Represents the state of the scanning process.
 * @author Irtiza Aziz
 * @author Irtiza Aziz
 */
sealed interface ScanState {
    /** Initial state - camera is active, waiting for user to capture */
    data object Idle : ScanState
    
    /** User has captured, AI is processing */
    data object Analyzing : ScanState
    
    /** Analysis complete, result available */
    data class ResultFound(val result: WasteAnalysisResult) : ScanState
    
    /** Error occurred during analysis */
    data class Error(val message: String) : ScanState
}
