package dev.academy.service;

import org.springframework.data.jpa.repository.JpaRepository;

final class Records {
    private Records() {}

    static <T> T get(JpaRepository<T, Long> repository, Long id, String resource) {
        return repository.findById(id).orElseThrow(() -> DomainException.missing(resource + " №" + id));
    }

    static <T> void remove(JpaRepository<T, Long> repository, Long id, String resource) {
        repository.delete(get(repository, id, resource));
        repository.flush();
    }
}
