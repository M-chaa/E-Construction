package com.econstruction.constants;

public final class Messages {

    public static final String APPLICATION_NOT_FOUND = "Demande introuvable";
    public static final String DOCUMENT_NOT_FOUND = "Document introuvable";
    public static final String DOCUMENT_FILE_NOT_FOUND = "Fichier document introuvable";
    public static final String REPORT_NOT_FOUND = "Rapport introuvable";
    public static final String REPORT_FILE_NOT_FOUND = "Fichier rapport introuvable";
    public static final String LEGACY_REPORT_NOT_FOUND = "Report introuvable";
    public static final String LEGACY_REPORT_FILE_NOT_FOUND = "Fichier report introuvable";
    public static final String USER_NOT_CITIZEN = "L'user connecte n'est pas un citizen";
    public static final String AUTHENTICATED_USER_NOT_FOUND = "Authenticated user not found";
    public static final String USER_NOT_FOUND = "User introuvable";

    public static final String INVALID_APPLICATION_JSON = "Le contenu JSON de la application est invalid";
    public static final String APPLICATION_REQUIRED = "Les informations de la application sont obligatoires";
    public static final String PROJECT_DESCRIPTION_REQUIRED = "La description du projet est obligatoire";
    public static final String LAND_ADDRESS_REQUIRED = "L'address du terrain est obligatoire";
    public static final String LAND_AREA_MIN = "La superficie du terrain doit etre superieure ou egale a 1";
    public static final String WORK_TYPE_REQUIRED = "Le type de travaux est obligatoire";
    public static final String DOCUMENT_REQUIRED = "Au moins un document est obligatoire";
    public static final String FILE_DOCUMENT_TYPE_REQUIRED = "Chaque file doit avoir un type de document";
    public static final String DOCUMENT_TYPE_REQUIRED = "Le type de document est obligatoire pour chaque file";
    public static final String FILE_REQUIRED_FOR_EACH_DOCUMENT = "Chaque document doit contenir un file valid";

    public static final String ONLY_DRAFT_OR_SUBMITTED_CAN_BE_UPDATED = "Seules les applications brouillon ou soumises peuvent etre modifiees";
    public static final String ONLY_DRAFT_CAN_BE_DELETED = "Seules les applications brouillon peuvent etre supprimees";
    public static final String ONLY_SUBMITTED_CAN_BE_TECHNICALLY_VALIDATED = "Seules les applications soumises peuvent etre valides techniquement";
    public static final String APPLICATION_DOCUMENTS_REQUIRED_BEFORE_VALIDATION = "La application doit contenir des documents avant validation";
    public static final String ONLY_TECHNICALLY_VALIDATED_CAN_BE_APPROVED = "Seules les applications validees techniquement peuvent etre approuvees";
    public static final String TECHNICAL_AGENT_CANNOT_MODIFY_CLOSED_APPLICATION = "Une application approuvee ou terminee ne peut plus etre modifiee par l'agent technique";
    public static final String SECRETARY_CANNOT_MODIFY_CLOSED_APPLICATION = "Une application rejetee ou terminee ne peut plus etre modifiee";
    public static final String ADDITIONAL_DOCUMENTS_ONLY_FOR_ACTIVE_APPLICATION = "Des documents complementaires peuvent etre demandes uniquement pour une application en cours";
    public static final String REQUESTED_DOCUMENTS_REQUIRED = "La liste des documents demandes est obligatoire";
    public static final String CANNOT_VALIDATE_WITHOUT_DOCUMENTS = "Impossible de valider une application sans documents";

    public static final String ADDITIONAL_DOCUMENTS_REQUESTED = "Documents complementaires demandes";
    public static final String DOCUMENT_VALIDATED_BY_TECHNICAL_SERVICE = "Document valid par le service technique";
    public static final String DOCUMENTS_VALIDATED = "Documents valides";
    public static final String DOCUMENTS_VALIDATED_COMMENT = "Documents valides par l'agent technique";
    public static final String APPLICATION_APPROVED_TITLE = "Application approuvee";
    public static final String APPLICATION_APPROVED_COMMENT = "Application approuvee par le secretaire";
    public static final String APPLICATION_REJECTED_TITLE = "Application rejetee";
    public static final String PERMIT_GENERATED_TITLE = "Permis genere";
    public static final String REPORT_GENERATED_COMMENT = "Rapport JasperReports genere et associe a l'application";

    public static final String DOCUMENT_STORAGE_DIRECTORY_CREATION_FAILED = "Impossible de create le dossier de stockage des documents";
    public static final String DOCUMENTS_UPLOAD_ONLY_BEFORE_TECHNICAL_VALIDATION = "Les documents peuvent etre deposes avant la validation technique uniquement";
    public static final String DOCUMENTS_DELETE_ONLY_BEFORE_TECHNICAL_VALIDATION = "Les documents peuvent etre supprimes avant la validation technique uniquement";
    public static final String INVALID_FILE_NAME = "Nom de file invalid";
    public static final String DOCUMENT_STORAGE_FAILED = "Impossible de stocker le document";
    public static final String DOCUMENT_FILE_REQUIRED = "Le file du document est obligatoire";
    public static final String FILE_TOO_LARGE = "La taille maximale par file est de 5 MB";
    public static final String INVALID_FILE_FORMAT = "Formats autorises: PDF, JPG, JPEG, PNG";

    public static final String EMAIL_ALREADY_USED = "Email deja utilise";
    public static final String NATIONAL_ID_ALREADY_USED = "NATIONAL_ID_COPY deja utilise";
    public static final String INVALID_CREDENTIALS = "Identifiants invalids";
    public static final String INVALID_LOGIN = "Email ou mot de passe incorrect";
    public static final String ACCESS_DENIED = "Access denied";
    public static final String VALIDATION_FAILED = "Validation failed";
    public static final String TOTAL_FILE_SIZE_TOO_LARGE = "La taille totale des files est trop grande";
    public static final String INTERNAL_SERVER_ERROR = "Internal Server Error";

    public static final String REPORT_ONLY_FOR_APPROVED_APPLICATION = "Le rapport peut etre genere uniquement pour une application approuvee";
    public static final String INVALID_REPORT_PATH = "Chemin de rapport invalide";
    public static final String JASPER_REPORT_GENERATION_FAILED = "Impossible de generer le rapport JasperReports: ";
    public static final String JASPER_REPORT_REGENERATION_FAILED = "Impossible de regenerer le rapport JasperReports: ";

    public static final String CITIZEN_PERMIT_AVAILABLE_PREFIX = "Le permis de la demande ";
    public static final String CITIZEN_PERMIT_AVAILABLE_SUFFIX = " est disponible.";
    public static final String CITIZEN_DOCUMENTS_VALIDATED_PREFIX = "Les documents de la demande ";
    public static final String CITIZEN_DOCUMENTS_VALIDATED_SUFFIX = " ont ete valides";
    public static final String CITIZEN_ADDITIONAL_DOCUMENTS_PREFIX = "Des documents complementaires sont demandes pour la demande ";
    public static final String CITIZEN_APPLICATION_APPROVED_PREFIX = "Votre application ";
    public static final String CITIZEN_APPLICATION_APPROVED_SUFFIX = " est approuvee.";
    public static final String CITIZEN_APPLICATION_REJECTED_SUFFIX = " a ete rejetee: ";

    private Messages() {
    }
}
