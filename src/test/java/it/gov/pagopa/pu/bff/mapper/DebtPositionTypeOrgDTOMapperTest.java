package it.gov.pagopa.pu.bff.mapper;

import it.gov.pagopa.pu.bff.dto.generated.DebtPositionTypeOrgDTO;
import it.gov.pagopa.pu.bff.utils.TestUtils;
import it.gov.pagopa.pu.debtpositions.dto.generated.DebtPositionType;
import it.gov.pagopa.pu.debtpositions.dto.generated.DebtPositionTypeOrg;
import it.gov.pagopa.pu.debtpositions.dto.generated.DebtPositionTypeOrgBalanceCostDTO;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class DebtPositionTypeOrgDTOMapperTest {

  private final DebtPositionTypeOrgDTOMapper mapper = Mappers.getMapper(DebtPositionTypeOrgDTOMapper.class);

  @Test
  void givenDebtPositionTypeWhenMapThenMapItCorrectly() {
    DebtPositionTypeOrg debtPositionTypeOrg = TestUtils.getPodamFactory().manufacturePojo(DebtPositionTypeOrg.class);
    DebtPositionType debtPositionType = new DebtPositionType();
    debtPositionType.setDescription("Test Description");
    debtPositionType.setCode("Test Code");
    debtPositionType.setTaxonomyCode("Test Taxonomy Code");

    DebtPositionTypeOrgBalanceCostDTO dptobc = TestUtils.getPodamFactory().manufacturePojo(DebtPositionTypeOrgBalanceCostDTO.class);
    List<DebtPositionTypeOrgBalanceCostDTO> dptobcList = List.of(dptobc);

    DebtPositionTypeOrgDTO result = mapper.map(debtPositionTypeOrg, debtPositionType, "NotifyOutcomePushOrgSilServiceApplicationName", "AmountActualizationOrgSilServiceApplicationName", "spontaneousFormCode", dptobcList);

    TestUtils.reflectionEqualsByName(debtPositionTypeOrg, result);
    TestUtils.checkNotNullFields(result);

    assertEquals("Test Description", result.getDebtPositionTypeDescription());
    assertEquals("Test Code", result.getDebtPositionTypeCode());
    assertEquals("Test Taxonomy Code", result.getDebtPositionTypeTaxonomyCode());
    assertEquals("NotifyOutcomePushOrgSilServiceApplicationName", result.getNotifyOutcomePushOrgSilServiceApplicationName());
    assertEquals("AmountActualizationOrgSilServiceApplicationName", result.getAmountActualizationOrgSilServiceApplicationName());
    assertEquals(dptobcList, result.getDebtPositionTypeOrgBalanceCosts());
  }

  @Test
  void givenNullDebtPositionTypeAndNullApplicationNamesWhenMapThenMapWithNullFields() {
    DebtPositionTypeOrg debtPositionTypeOrg = TestUtils.getPodamFactory().manufacturePojo(DebtPositionTypeOrg.class);

    DebtPositionTypeOrgDTO result = mapper.map(debtPositionTypeOrg, null, null, null, null, null);

    TestUtils.reflectionEqualsByName(debtPositionTypeOrg, result);

    assertNull(result.getDebtPositionTypeDescription());
    assertNull(result.getDebtPositionTypeCode());
    assertNull(result.getDebtPositionTypeTaxonomyCode());
    assertNull(result.getNotifyOutcomePushOrgSilServiceApplicationName());
    assertNull(result.getAmountActualizationOrgSilServiceApplicationName());
    assertNull(result.getDebtPositionTypeOrgBalanceCosts());
  }
}
