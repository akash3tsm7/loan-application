package com.akash.loan_application.mapper;

import com.akash.loan_application.dto.ApplicantProfile;
import com.akash.loan_application.dto.LoanRequestDTO;
import com.akash.loan_application.dto.LoanResponseDTO;
import com.akash.loan_application.dto.UserProfile;
import com.akash.loan_application.entity.LoanApplication;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring" , unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface LoanMapper {

    LoanApplication toEntity(LoanRequestDTO dto);

    LoanResponseDTO toResponse(LoanApplication loan);

    List<LoanResponseDTO> toResponseList(List<LoanApplication> loans);

    ApplicantProfile toApplicant(UserProfile profile);
}
