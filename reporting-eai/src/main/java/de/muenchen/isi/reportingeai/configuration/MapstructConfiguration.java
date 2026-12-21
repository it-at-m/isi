package de.muenchen.isi.reportingeai.configuration;

import org.mapstruct.InjectionStrategy;
import org.mapstruct.MapperConfig;
import org.mapstruct.MappingConstants;
import org.mapstruct.NullValueMappingStrategy;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.SubclassExhaustiveStrategy;

@MapperConfig(
        unmappedTargetPolicy = ReportingPolicy.ERROR,
        injectionStrategy = InjectionStrategy.CONSTRUCTOR,
        subclassExhaustiveStrategy = SubclassExhaustiveStrategy.RUNTIME_EXCEPTION,
        nullValueIterableMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT,
        // Für Generierung der Spring-relevanten Bestandteile in MapperImpl
        componentModel = MappingConstants.ComponentModel.SPRING
)
public class MapstructConfiguration {
}
