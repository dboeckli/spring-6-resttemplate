package guru.springframework.spring6resttemplate.dto;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class BeerDTOPageImplTest {

    private static final List<BeerDTO> CONTENT = List.of(BeerDTO.builder().beerName("Mango Bobs").build());

    @Test
    void usesDefaultsWhenPageMetaIsNull() {
        BeerDTOPageImpl<BeerDTO> page = new BeerDTOPageImpl<>(CONTENT, (PageMeta) null);

        assertThat(page.getNumber()).isZero();
        assertThat(page.getSize()).isEqualTo(1);
        assertThat(page.getTotalElements()).isEqualTo(1);
    }

    @Test
    void usesDefaultsWhenPageMetaValuesAreNull() {
        BeerDTOPageImpl<BeerDTO> page = new BeerDTOPageImpl<>(CONTENT, new PageMeta(null, null, null, null));

        assertThat(page.getNumber()).isZero();
        assertThat(page.getSize()).isEqualTo(1);
        assertThat(page.getTotalElements()).isEqualTo(1);
    }

    @Test
    void usesDefaultsWhenPageSizeIsNull() {
        BeerDTOPageImpl<BeerDTO> page = new BeerDTOPageImpl<>(CONTENT, new PageMeta(null, 2, 55L, 6));

        assertThat(page.getNumber()).isZero();
        assertThat(page.getSize()).isEqualTo(1);
        assertThat(page.getTotalElements()).isEqualTo(55);
    }

    @Test
    void usesProvidedPageMeta() {
        BeerDTOPageImpl<BeerDTO> page = new BeerDTOPageImpl<>(CONTENT, new PageMeta(10, 2, 55L, 6));

        assertThat(page.getNumber()).isEqualTo(2);
        assertThat(page.getSize()).isEqualTo(10);
        assertThat(page.getTotalElements()).isEqualTo(55);
    }

    @Test
    void supportsSimpleContentConstructor() {
        BeerDTOPageImpl<BeerDTO> page = new BeerDTOPageImpl<>(CONTENT);

        assertThat(page.getContent()).containsExactlyElementsOf(CONTENT);
        assertThat(page.getTotalElements()).isEqualTo(1);
    }

    @Test
    void supportsPageableConstructor() {
        BeerDTOPageImpl<BeerDTO> page = new BeerDTOPageImpl<>(CONTENT, PageRequest.of(1, 5), 12);

        assertThat(page.getNumber()).isEqualTo(1);
        assertThat(page.getSize()).isEqualTo(5);
        assertThat(page.getTotalElements()).isEqualTo(12);
    }

}
