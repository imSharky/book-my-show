package com.scaler.bookmyshow.models;

import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToMany;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Actor extends BaseModel{
	private String name;
	@ManyToMany(mappedBy = "actors")  //bcos same relation actor also in movie
	private List<Movie> movies;
}
// Actor: Movie
// 1    : m
// m     :  1
// m:m