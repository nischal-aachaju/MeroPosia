package com.example.meropoisa.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.meropoisa.repo.ImageRepo

class ImageViewModel(private val imageRepo: ImageRepo) : ViewModel() {

    private val _imageUrl = MutableLiveData<String?>()
    val imageUrl: MutableLiveData<String?> get() = _imageUrl

    private val _isUploading = MutableLiveData<Boolean>()
    val isUploading: MutableLiveData<Boolean> get() = _isUploading

    fun uploadImage(context: Context, imageUri: Uri, callback: (String?) -> Unit) {
        _isUploading.postValue(true)
        imageRepo.uploadImage(context, imageUri) { url ->
            _isUploading.postValue(false)
            _imageUrl.postValue(url)
            callback(url)
        }
    }
}
