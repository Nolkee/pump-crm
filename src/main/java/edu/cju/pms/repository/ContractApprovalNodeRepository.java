package edu.cju.pms.repository;

import edu.cju.pms.entity.contract.ContractApprovalNode;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ContractApprovalNodeRepository extends JpaRepository<ContractApprovalNode, Long> {
    List<ContractApprovalNode> findByContractIdOrderByStepOrderAsc(Long contractId);
    void deleteByContractId(Long contractId);
}
