package com.example.vanjadragojevic2022200185.models

data class CategoryModel(
    val name : String,
    val coverUrl : String,
    var songs : List<String>
){
    constructor() : this("","",listOf())
}
