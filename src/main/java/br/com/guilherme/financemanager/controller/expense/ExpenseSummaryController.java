package br.com.guilherme.financemanager.controller.expense;

import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/expenses/summary")
@AllArgsConstructor
public class ExpenseSummaryController {
}
