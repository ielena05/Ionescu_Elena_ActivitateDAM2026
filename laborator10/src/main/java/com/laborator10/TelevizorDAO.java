package com.laborator10;


import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Delete;
import androidx.room.Update;

import java.util.List;

    @Dao
    public interface TelevizorDAO {

        @Insert
        void insert(Televizor televizor);

        @Query("SELECT * FROM televizoare")
        List<Televizor> getAll();

        @Query("SELECT * FROM televizoare WHERE firma = :firma")
        List<Televizor> getByFirma(Firma firma);

        @Delete
        void delete(Televizor televizor);

        @Update
        void update(Televizor televizor);
    }

