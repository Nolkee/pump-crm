package cn.cju.pumpcrm;

import org.hibernate.Hibernate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;

final class Crud {
    private Crud() {}

    static <T extends RecordEntity> List<T> list(JpaRepository<T, Long> repo, String property) {
        Sort order = Sort.by(Sort.Direction.DESC, property);
        return repo.findAll(property.equals("id") ? order : order.and(Sort.by(Sort.Direction.DESC, "id")));
    }

    @SuppressWarnings("unchecked")
    static <T extends RecordEntity> T require(JpaRepository<T, Long> repo, long id) {
        return (T) Hibernate.unproxy(repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "记录不存在")));
    }

    static <T extends RecordEntity> T create(JpaRepository<T, Long> repo, T input) {
        input.id = null;
        input.version = null;
        return repo.saveAndFlush(input);
    }

    static <T extends RecordEntity> T update(JpaRepository<T, Long> repo, T existing, T input) {
        if (!Objects.equals(existing.version, input.version)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "记录已更新，请刷新列表后重试");
        }
        input.id = existing.id;
        return repo.saveAndFlush(input);
    }

    static <T extends RecordEntity> void remove(JpaRepository<T, Long> repo, T existing) {
        repo.delete(existing);
        repo.flush();
    }
}
