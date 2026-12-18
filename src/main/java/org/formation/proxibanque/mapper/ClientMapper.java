package org.formation.proxibanque.mapper;

import org.formation.proxibanque.dto.ClientCreateDto;
import org.formation.proxibanque.dto.ClientDto;
import org.formation.proxibanque.dto.ClientUpdateDto;
import org.formation.proxibanque.entity.Client;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ClientMapper {

    ClientDto toDto(Client client);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "compteCourant", ignore = true)
    @Mapping(target = "compteEpargne", ignore = true)
    @Mapping(target = "comptes", ignore = true)
    @Mapping(target = "cartes", ignore = true)
    @Mapping(target = "placements", ignore = true)
    Client toEntity(ClientCreateDto dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE, ignoreByDefault = true)
    @Mapping(target = "adresse")
    @Mapping(target = "codePostal")
    @Mapping(target = "ville")
    @Mapping(target = "telephone")
    void updateEntity(@MappingTarget Client client, ClientUpdateDto dto);
}
