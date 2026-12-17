package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.model.Skill;

import java.util.List;

public interface SkillService {

    /**
     * Turns skill names from a request into Skill entities.
     * Existing skills are reused (case-insensitive match); unknown names are
     * created with category "General". Blank names and duplicates are ignored.
     */
    List<Skill> resolveSkills(List<String> skillNames);
}
