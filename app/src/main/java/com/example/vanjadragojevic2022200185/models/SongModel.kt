package com.example.vanjadragojevic2022200185.models

data class SongModel(
    val id : String,
    val title : String,
    val subtitle : String,
    val url : String,
    val coverUrl : String,
){
    constructor() : this("","","","","")

}
