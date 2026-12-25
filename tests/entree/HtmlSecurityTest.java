package entree;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HtmlSecurityTest {
    @Test
    void echappeLesBalisesEtLesCaracteresDangereux() {
        assertEquals("&lt;script&gt;alert(&#39;x&#39;)&lt;/script&gt;",
                Html.e("<script>alert('x')</script>"));
    }

    @Test
    void echappeLesValeursDesOptions() {
        String option = Html.option("\" autofocus onfocus=\"alert(1)", "<admin>", false);
        assertFalse(option.contains("\" autofocus"));
        assertTrue(option.contains("&quot; autofocus"));
        assertTrue(option.contains("&lt;admin&gt;"));
    }

    @Test
    void echappeLesValeursDesChampsCaches() {
        String champ = Html.cache("csrf", "\" onmouseover=\"alert(1)");
        assertFalse(champ.contains("value=\"\" onmouseover"));
        assertTrue(champ.contains("&quot; onmouseover"));
    }

    @Test
    void echappeLeNomAfficheDansUnePersonne() {
        String rendu = Html.personne("<img src=x onerror=alert(1)>");
        assertFalse(rendu.contains("<img"));
        assertTrue(rendu.contains("&lt;img"));
    }
}
