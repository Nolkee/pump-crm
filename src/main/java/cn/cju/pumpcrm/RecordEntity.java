package cn.cju.pumpcrm;

import jakarta.persistence.*;

@MappedSuperclass
public abstract class RecordEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Version
    public Long version;
}
