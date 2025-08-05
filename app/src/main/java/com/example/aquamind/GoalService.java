package com.example.aquamind;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface GoalService {
    @GET("/goal")
    Call<Goal> getGoal(
            @Query("height") int height,
            @Query("weight") int weight
    );
}