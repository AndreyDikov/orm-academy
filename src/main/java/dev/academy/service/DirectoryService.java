package dev.academy.service;

import dev.academy.dto.Requests.*;
import dev.academy.dto.Views.*;
import dev.academy.entity.*;
import dev.academy.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Locale;
import org.springframework.data.domain.Sort;
import static dev.academy.service.DomainException.*;
import static dev.academy.service.Records.*;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class DirectoryService {
    private final UserRepository users;
    private final ProfileRepository profiles;
    private final CategoryRepository categories;
    private final TagRepository tags;

    public List<PersonView> users() {
        return users.findAll(Sort.by("id")).stream().map(Mapper::person).toList();
    }

    public PersonView user(Long id) {
        return Mapper.person(get(users, id, "пользователь"));
    }

    @Transactional
    public PersonView saveUser(Long id, Person input) {
        User user = id == null ? new User() : get(users, id, "пользователь");
        if (id != null && user.getRole() != input.role()) {
            throw conflict("Роль пользователя задаётся при создании");
        }
        String email = input.email().toLowerCase(Locale.ROOT);
        if (users.existsByEmailIgnoreCaseAndIdNot(email, id == null ? 0L : id)) {
            throw conflict("Этот адрес электронной почты уже зарегистрирован");
        }
        user.setName(input.name().strip());
        user.setEmail(email);
        user.setRole(input.role());
        return Mapper.person(users.save(user));
    }

    @Transactional
    public void deleteUser(Long id) {
        profiles.findByUserId(id).ifPresent(profiles::delete);
        remove(users, id, "пользователь");
    }

    public ProfileView profile(Long id) {
        return Mapper.profile(profiles.findByUserId(id).orElseThrow(() -> missing("профиль")));
    }

    @Transactional
    public ProfileView saveProfile(Long id, Details data) {
        Profile profile = profiles.findByUserId(id).orElseGet(Profile::new);
        profile.setUser(get(users, id, "пользователь"));
        profile.setBio(data.bio());
        profile.setAvatarUrl(data.avatarUrl());
        return Mapper.profile(profiles.save(profile));
    }

    @Transactional
    public void deleteProfile(Long id) {
        profiles.delete(profiles.findByUserId(id).orElseThrow(() -> missing("профиль")));
    }

    public List<Label> categories() {
        return categories.findAll(Sort.by("name")).stream().map(Mapper::category).toList();
    }

    @Transactional
    public Label saveCategory(Long id, Name data) {
        Category item = id == null ? new Category() : get(categories, id, "категория");
        item.setName(data.name().strip());
        return Mapper.category(categories.save(item));
    }

    @Transactional
    public void deleteCategory(Long id) {
        remove(categories, id, "категория");
    }

    public List<Label> tags() {
        return tags.findAll(Sort.by("name")).stream().map(Mapper::tag).toList();
    }

    @Transactional
    public Label saveTag(Long id, Name data) {
        Tag item = id == null ? new Tag() : get(tags, id, "тег");
        item.setName(data.name().strip());
        return Mapper.tag(tags.save(item));
    }

    @Transactional
    public void deleteTag(Long id) {
        remove(tags, id, "тег");
    }
}
