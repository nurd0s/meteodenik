package cz.utb.meteodenik.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.R
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme

/**
 * Cvičení 7.1 – vizitková karta.
 *
 * Šířku karty (obrazovka minus 16 dp z každé strany) řeší volající přes
 * `Modifier.padding(horizontal = 16.dp)`; karta sama se roztáhne na dostupnou šířku.
 */
@Composable
fun VizitkaKarta(
    jmeno: String,
    obor: String,
    email: String,
    modifier: Modifier = Modifier,
) {
    val avatarPopis = stringResource(R.string.vizitka_avatar_popis, jmeno)
    val emailPopis = stringResource(R.string.vizitka_email_popis, email)

    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // clip MUSÍ být před background, jinak se obarví celý čtverec
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    // čtečka obrazovky má říct celé jméno, ne písmena iniciál
                    .clearAndSetSemantics { contentDescription = avatarPopis },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = inicialy(jmeno),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // weight(1f) = text se zalomí místo přetečení (důležité pro fontScale 1.5)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = jmeno,
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = obor,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = email,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.semantics { contentDescription = emailPopis },
                )
            }
        }
    }
}


private fun inicialy(jmeno: String): String =
    jmeno.trim()
        .split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
        .take(2)
        .joinToString("") { it.first().uppercase() }

// ---------- Náhledy: světlý, tmavý, zvětšené písmo ----------

private const val UKAZKA_JMENO = "Nurdos Akhmedov"
private const val UKAZKA_OBOR = "Softwarové inženýrství, 1. ročník"
private const val UKAZKA_EMAIL = "akhmedov@utb.cz"

@Preview(name = "Světlý", showBackground = true)
@Composable
private fun VizitkaKartaSvetlyPreview() {
    MeteoDenikTheme(darkTheme = false) {
        VizitkaKarta(UKAZKA_JMENO, UKAZKA_OBOR, UKAZKA_EMAIL, Modifier.padding(horizontal = 16.dp))
    }
}

@Preview(
    name = "Tmavý",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES or Configuration.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun VizitkaKartaTmavyPreview() {
    MeteoDenikTheme(darkTheme = true) {
        VizitkaKarta(UKAZKA_JMENO, UKAZKA_OBOR, UKAZKA_EMAIL, Modifier.padding(horizontal = 16.dp))
    }
}

@Preview(name = "Písmo 1.5×", showBackground = true, fontScale = 1.5f)
@Composable
private fun VizitkaKartaVelkePismoPreview() {
    MeteoDenikTheme(darkTheme = false) {
        VizitkaKarta(UKAZKA_JMENO, UKAZKA_OBOR, UKAZKA_EMAIL, Modifier.padding(horizontal = 16.dp))
    }
}
