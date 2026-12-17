package com.huseynelekber.javamaps3.roomdb;

import androidx.room.Database;
import androidx.room.RoomDatabase;

import com.huseynelekber.javamaps3.model.Place;

@Database(entities = Place.class , version = 1)
public abstract class Placedatabase  extends RoomDatabase {
    public abstract PlaceDao placeDao();
}
