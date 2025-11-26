package com.nycollas.models.interfaces;

import java.util.List;

import com.nycollas.models.Goal;

public interface GoalDAO {
    void createGoal(Goal goal);
    List<Goal> findGoalsByUserAndAccount(int userId, int accountId);
}