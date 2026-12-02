package cn.cju.pumpcrm;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

import static cn.cju.pumpcrm.Crud.*;
import static cn.cju.pumpcrm.CurrentUser.requireOwner;

@RestController
@RequestMapping("/api")
class DailyController {
    private final ItineraryRepository itineraries;
    private final WeeklyRepository reports;
    private final CurrentUser users;
    private final WeeklyAssistant assistant;

    DailyController(ItineraryRepository itineraries, WeeklyRepository reports, CurrentUser users, WeeklyAssistant assistant) {
        this.itineraries = itineraries;
        this.reports = reports;
        this.users = users;
        this.assistant = assistant;
    }

    @GetMapping("/csrf")
    Map<String, String> csrf(CsrfToken token) {
        return Map.of("token", token.getToken(), "header", token.getHeaderName(), "parameter", token.getParameterName());
    }

    @GetMapping("/session")
    CurrentUser.Identity session(Authentication auth) {
        return users.identify(auth);
    }

    @GetMapping("/itineraries")
    List<Itinerary> itineraries() {
        return list(itineraries, "workDate");
    }

    @PostMapping("/itineraries") @ResponseStatus(HttpStatus.CREATED)
    Itinerary createItinerary(@Valid @RequestBody Itinerary input, Authentication auth) {
        input.employeeId = users.identify(auth).employeeId();
        return create(itineraries, input);
    }

    @PutMapping("/itineraries/{id}")
    Itinerary editItinerary(@PathVariable long id, @Valid @RequestBody Itinerary input, Authentication auth) {
        var previous = require(itineraries, id);
        requireOwner(users.identify(auth), previous.employeeId);
        input.employeeId = previous.employeeId;
        return update(itineraries, previous, input);
    }

    @DeleteMapping("/itineraries/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteItinerary(@PathVariable long id, Authentication auth) {
        var previous = require(itineraries, id);
        requireOwner(users.identify(auth), previous.employeeId);
        remove(itineraries, previous);
    }

    @GetMapping("/reports")
    List<WeeklyReport> reports(Authentication auth) {
        var identity = users.identify(auth);
        return identity.manager() ? list(reports, "weekStart")
                : reports.findByEmployeeIdOrderByWeekStartDesc(identity.employeeId());
    }

    @PostMapping("/reports") @ResponseStatus(HttpStatus.CREATED)
    WeeklyReport createReport(@Valid @RequestBody WeeklyReport input, Authentication auth) {
        validateMonday(input.weekStart);
        input.employeeId = users.identify(auth).employeeId();
        return create(reports, input);
    }

    @PutMapping("/reports/{id}")
    WeeklyReport editReport(@PathVariable long id, @Valid @RequestBody WeeklyReport input, Authentication auth) {
        validateMonday(input.weekStart);
        var previous = require(reports, id);
        requireOwner(users.identify(auth), previous.employeeId);
        input.employeeId = previous.employeeId;
        return update(reports, previous, input);
    }

    @DeleteMapping("/reports/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteReport(@PathVariable long id, Authentication auth) {
        var previous = require(reports, id);
        requireOwner(users.identify(auth), previous.employeeId);
        remove(reports, previous);
    }

    record DraftRequest(@NotNull LocalDate weekStart, @Size(max = 2000) String summary,
                        @Size(max = 2000) String nextPlan) {}

    @PostMapping("/reports/draft")
    WeeklyAssistant.Draft draft(@Valid @RequestBody DraftRequest request, Authentication auth) {
        validateMonday(request.weekStart());
        long employeeId = users.identify(auth).employeeId();
        var inputs = itineraries.findByEmployeeIdAndWorkDateBetweenOrderByWorkDateAsc(employeeId,
                request.weekStart(), request.weekStart().plusDays(6));
        return assistant.generate(request, inputs);
    }

    private void validateMonday(LocalDate date) {
        if (date.getDayOfWeek() != DayOfWeek.MONDAY) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "周起始日期请选择星期一");
        }
        if (date.isBefore(LocalDate.of(2000, 1, 1))
                || date.isAfter(LocalDate.now(ZoneId.of("Asia/Shanghai")).plusYears(2))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "周起始日期超出可用范围");
        }
    }
}
