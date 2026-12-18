package org.formation.proxibanque.mapper;

import org.formation.proxibanque.dto.PlacementDto;
import org.formation.proxibanque.entity.Placement;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface PlacementMapper {

    PlacementDto toDto(Placement placement);
}
