package fr.annuairebatiment.ui

internal const val QUALIBAT_DIRECTORY_URL =
    "https://www.qualibat.com/annuaire-entreprises-qualifiees"
internal const val QUALIBAT_VERIFY_LABEL =
    "Vérifier la situation actuelle sur le site Qualibat"

internal fun qualibatVerificationInstructions(hasSiret: Boolean): String =
    if (hasSiret) {
        "Les qualifications Qualibat ne sont pas importées ici. Copiez le SIRET, puis collez-le dans l’annuaire officiel pour vérifier l’établissement, les activités et la validité."
    } else {
        "Les qualifications Qualibat ne sont pas importées ici. Recherchez l’entreprise par son nom dans l’annuaire officiel. Vous pouvez renseigner son SIRET dans la fiche pour faciliter la vérification."
    }
