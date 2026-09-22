package br.com.guilherme.financemanager.specification;

import br.com.guilherme.financemanager.dto.filter.ExpenseFilterDTO;
import br.com.guilherme.financemanager.entity.ExpenseEntity;
import br.com.guilherme.financemanager.enums.ExpenseCategory;
import br.com.guilherme.financemanager.enums.ExpenseStatus;
import lombok.NonNull;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.List;

public final class ExpenseSpecifications {

    private ExpenseSpecifications() {
        throw new UnsupportedOperationException(
                "Esta é uma classe utilitária e não deve ser instanciada"
        );
    }

    private static final String FIELD_CATEGORY = "category";
    private static final String FIELD_STATUS = "status";
    private static final String FIELD_DATE = "date";
    private static final String FIELD_USER = "user";
    private static final String FIELD_NAME = "name";

    public static Specification<ExpenseEntity> withFilter(final ExpenseFilterDTO filter, final String username) {
        return Specification.allOf(
                belongsToUser(username),
                byCategories(filter.getCategories()),
                byStatuses(filter.getStatuses()),
                byDateFrom(filter.getDateFrom()),
                byDateTo(filter.getDateTo())
        );
    }

    private static Specification<ExpenseEntity> byCategories(final List<ExpenseCategory> categories) {
        return applyIfNotEmpty(categories, (root, query, cb) -> root.get(FIELD_CATEGORY).in(categories));
    }

    private static Specification<ExpenseEntity> byStatuses(final List<ExpenseStatus> statuses) {
        return applyIfNotEmpty(statuses,  (root, query, cb) -> root.get(FIELD_STATUS).in(statuses));
    }

    private static Specification<ExpenseEntity> byDateFrom(final LocalDate dateFrom) {
        return dateFrom == null ? Specification.unrestricted() : (root, query, cb) ->
                cb.greaterThanOrEqualTo(root.get(FIELD_DATE), dateFrom);
    }

    private static Specification<ExpenseEntity> byDateTo(final LocalDate dateTo) {
        return dateTo == null ? Specification.unrestricted() : (root, query, cb) ->
                cb.lessThanOrEqualTo(root.get(FIELD_DATE), dateTo);
    }

    private static Specification<ExpenseEntity> belongsToUser(final String username) {
        return ((root, query, cb) -> cb.equal(root.get(FIELD_USER).get(FIELD_NAME), username));
    }

    private static <T> Specification<ExpenseEntity> applyIfNotEmpty(final List<T> values,
            @NonNull final Specification<ExpenseEntity> spec) {

        return values == null || values.isEmpty() ? Specification.unrestricted() : spec;
    }
}
