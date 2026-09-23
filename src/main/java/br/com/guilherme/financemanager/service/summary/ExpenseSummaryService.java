package br.com.guilherme.financemanager.service.summary;

import br.com.guilherme.financemanager.dto.summary.MonthlySummaryResponseDTO;

public interface ExpenseSummaryService {
    MonthlySummaryResponseDTO getMonthlySummary(String username, int year, int month);
}
