package com.laborator10;

import androidx.room.Database;
import androidx.room.RoomDatabase;

    @Database(entities = {Televizor.class}, version = 1, exportSchema = false)
    public abstract class BazaDeDate extends RoomDatabase {

        public abstract TelevizorDAO getTelevizorDAO();

    }
