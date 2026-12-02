package cn.cju.pumpcrm;

public final class DomainTypes {
    private DomainTypes() {}

    public enum Department { SALES, SYSTEMS, EXPORT }
    public enum Gender { FEMALE, MALE, UNSPECIFIED }
    public enum ContactDuty { DECISION_MAKER, SUPERVISOR, STAFF }
    public enum ProductCategory { PUMP, PART, SYSTEM }
    public enum ReferenceKind { OPPORTUNITY, CONTRACT, SERVICE, VISIT }
}
