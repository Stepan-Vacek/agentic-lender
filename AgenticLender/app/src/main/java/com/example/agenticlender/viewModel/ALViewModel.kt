package com.example.agenticlender.viewModel

import android.content.ContentValues
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.agenticlender.data.Broker
import com.example.agenticlender.data.MortgageRecord
import com.example.agenticlender.data.PropertySpec
import com.example.agenticlender.data.RetrofitInstance
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

class ALViewModel: ViewModel() {
    private val _brokers = MutableStateFlow<ArrayList<Broker>?>(null)
    val brokers = _brokers.asStateFlow()
    private val _propertySpec = MutableStateFlow<PropertySpec?>(null)
    val propertySpec = _propertySpec.asStateFlow()
    private val _mortgageRecord = MutableStateFlow<MortgageRecord?>(null)
    val mortgageRecord = _mortgageRecord.asStateFlow()
    private val _newUser = MutableStateFlow<Boolean>(false)
    val newUser = _newUser.asStateFlow()
    private val _loggedIn = MutableStateFlow<Boolean>(false)
    val loggedIn = _loggedIn.asStateFlow()

    fun updateBrokers(brokers: ArrayList<Broker>) {
        _brokers.value = brokers
    }
    fun updateSpec(propertySpec: PropertySpec) {
        _propertySpec.value = propertySpec
    }
    fun updateRecord(mortgageRecord: MortgageRecord) {
        _mortgageRecord.value = mortgageRecord
    }
    fun updateNewUser(newUser: Boolean) {
        _newUser.value = newUser
    }
    fun updateLoggedIn(loggedIn: Boolean) {
        _loggedIn.value = loggedIn
    }
    fun postSpec(spec: PropertySpec) {
        viewModelScope.launch {
            try {
                RetrofitInstance.api.postAssessment(spec)
            } catch (e: CancellationException) {
                Log.w(ContentValues.TAG, "Somethings gone wrong")
                throw e
            } catch (e: Exception) {
                Log.w(ContentValues.TAG, "Its gone wrong")
                e.printStackTrace()
            }
        }
    }
}