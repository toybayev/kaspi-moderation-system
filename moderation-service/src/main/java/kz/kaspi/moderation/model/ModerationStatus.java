package kz.kaspi.moderation.model;

public enum ModerationStatus {


//      VIP клиент
//      Низкий риск + все правила пройдены
    AUTO_APPROVED,


//      Высокий риск
//     Нерабочее время + критичная категория
    MANUAL_REVIEW,

//    обращение в той же категории
    REJECTED
}
