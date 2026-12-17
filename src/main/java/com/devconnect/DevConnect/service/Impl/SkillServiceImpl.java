package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.SkillService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class SkillServiceImpl implements SkillService {

    private static final String DEFAULT_CATEGORY = "General";

    private final SkillRepository skillRepository;

    public SkillServiceImpl(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional
    public List<Skill> resolveSkills(List<String> skillNames) {
        if (skillNames == null || skillNames.isEmpty()) {
            return new ArrayList<>();
        }

        // Keep the first spelling of each name, drop blanks and case-insensitive duplicates
        Map<String, String> uniqueNames = new LinkedHashMap<>();
        for (String name : skillNames) {
            if (name != null && !name.isBlank()) {
                uniqueNames.putIfAbsent(name.trim().toLowerCase(), name.trim());
            }
        }

        List<Skill> skills = new ArrayList<>();
        for (String name : uniqueNames.values()) {
            Skill skill = skillRepository.findFirstByNameIgnoreCase(name)
                    .orElseGet(() -> skillRepository.save(new Skill(name, DEFAULT_CATEGORY)));
            skills.add(skill);
        }
        return skills;
    }
}
