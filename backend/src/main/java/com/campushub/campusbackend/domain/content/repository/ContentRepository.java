package com.campushub.campusbackend.domain.content.repository;

import com.campushub.campusbackend.application.content.dto.request.DemandListQuery;
import com.campushub.campusbackend.application.content.dto.request.InformationListQuery;
import com.campushub.campusbackend.domain.content.model.DemandContent;
import com.campushub.campusbackend.domain.content.model.InformationContent;
import java.util.List;
import java.util.Optional;

/**
 * 内容仓储接口。
 */
public interface ContentRepository {

    Optional<DemandContent> findDemandById(Long contentId);

    Optional<InformationContent> findInformationById(Long contentId);

    List<DemandContent> findDemands(DemandListQuery query);

    List<InformationContent> findInformation(InformationListQuery query);

    long countDemands(DemandListQuery query);

    long countInformation(InformationListQuery query);

    void saveDemand(DemandContent demand);

    void saveInformation(InformationContent information);

    void deleteById(Long contentId);

    boolean existsById(Long contentId);
}

