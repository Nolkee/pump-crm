package cn.cju.pumpcrm;

import org.hibernate.Hibernate;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
class CurrentUser {
    private final EmployeeRepository employees;
    private final RegionRepository regions;

    CurrentUser(EmployeeRepository employees, RegionRepository regions) {
        this.employees = employees;
        this.regions = regions;
    }

    record Identity(String username, long employeeId, String name, boolean manager, DomainTypes.Department department) {}

    Identity identify(Authentication auth) {
        Employee employee = (Employee) Hibernate.unproxy(employees.findByCode(SecurityConfig.ACCOUNT_EMPLOYEE.get(auth.getName()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "此账户没有关联营销人员")));
        return new Identity(auth.getName(), employee.id, employee.name, auth.getAuthorities().stream()
                .anyMatch(role -> role.getAuthority().equals("ROLE_MANAGER")),
                Crud.require(regions, employee.regionId).department);
    }

    static void requireManager(Authentication auth) {
        if (auth.getAuthorities().stream().noneMatch(role -> role.getAuthority().equals("ROLE_MANAGER"))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "此操作需要经理权限");
        }
    }

    static void requireOwner(Identity identity, long employeeId) {
        if (identity.employeeId() != employeeId) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "只能修改本人记录");
        }
    }
}
