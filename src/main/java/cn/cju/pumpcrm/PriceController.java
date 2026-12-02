package cn.cju.pumpcrm;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static cn.cju.pumpcrm.Crud.*;

@RestController
@RequestMapping("/api/prices")
class PriceController {
    private final PriceRepository prices;
    private final ProductRepository products;
    private final CurrentUser users;

    PriceController(PriceRepository prices, ProductRepository products, CurrentUser users) {
        this.prices = prices;
        this.products = products;
        this.users = users;
    }

    @GetMapping
    List<PriceEntry> prices(Authentication auth) {
        var identity = users.identify(auth);
        return identity.manager() ? list(prices, "id") : prices.findByDepartmentOrderByIdDesc(identity.department());
    }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    PriceEntry createPrice(@Valid @RequestBody PriceEntry input, Authentication auth) {
        permit(users.identify(auth), input.department);
        require(products, input.productId);
        return create(prices, input);
    }

    @PutMapping("/{id}")
    PriceEntry updatePrice(@PathVariable long id, @Valid @RequestBody PriceEntry input, Authentication auth) {
        var identity = users.identify(auth);
        var previous = require(prices, id);
        permit(identity, previous.department);
        permit(identity, input.department);
        require(products, input.productId);
        return update(prices, previous, input);
    }

    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    void deletePrice(@PathVariable long id, Authentication auth) {
        var previous = require(prices, id);
        permit(users.identify(auth), previous.department);
        remove(prices, previous);
    }

    private void permit(CurrentUser.Identity identity, DomainTypes.Department department) {
        if (!identity.manager() && identity.department() != department) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "只能维护本部门价格");
        }
    }
}
