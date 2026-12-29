package ru.companionlife.entity;

import net.minecraft.util.RandomSource;

/**
 * All in-game lines live here. Index order for characters: 0 = Alice, 1 = Mira.
 * Friendship tiers: 0 = знакомство (0-29), 1 = друг (30-69), 2 = близкий друг (70-100).
 * Gift indexes: 0 = diamond, 1 = gold ingot, 2 = sunflower.
 */
public final class CompanionDialogue {
    public static final String[] NAMES = {"Алиса", "Мира"};

    private static final String[][][] GREET = {
            { // Алиса
                    {"Привет! Я Алиса. Давай познакомимся поближе!",
                     "Ой, новое лицо! Ты тут живёшь?",
                     "Привет! Я пока только осматриваюсь, но этот мир мне уже нравится."},
                    {"Привет-привет! Рада тебя видеть.",
                     "О, это ты! Чем займёмся сегодня?",
                     "Я уже соскучилась, пока тебя не было."},
                    {"Мой любимый напарник пришёл! Поехали куда-нибудь?",
                     "Я тебе так рада! Расскажешь, что нового?",
                     "Вместе мы справимся с чем угодно, правда?"}
            },
            { // Мира
                    {"Привет. Я Мира. Пока присматриваюсь к тебе.",
                     "Здравствуй. Не ожидала гостей.",
                     "Привет. Я немного молчаливая, но рада тебя видеть."},
                    {"Хорошо, что ты заглянул.",
                     "Привет. Спокойной дороги сегодня.",
                     "А, это ты. Я уже начала привыкать."},
                    {"Ты всегда приходишь вовремя. Спасибо.",
                     "Рядом с тобой спокойно. Это ценно.",
                     "Мне нравится, что ты возвращаешься. Правда."}
            }
    };

    private static final String[][] GIFT_THANKS = {
            { // Алиса
                    "Ух ты, алмаз! Спасибо, это очень щедро!",
                    "Золото! Я давно о таком мечтала!",
                    "Подсолнух! Он такой солнечный, спасибо!"
            },
            { // Мира
                    "Алмаз. Редкая вещь. Спасибо.",
                    "Золото... Благодарю. Я это запомню.",
                    "Подсолнух. Тёплый подарок, спасибо тебе."
            }
    };

    private static final String[][] IDLE = {
            { // Алиса
                    "Знаешь, здесь так много всего интересного!",
                    "Я бы хотела заглянуть в тот дом с лифтом.",
                    "Мне кажется, что я слышу, как шуршат блоки. Или это я?"
            },
            { // Мира
                    "Тихо тут. Мне это нравится.",
                    "Если понадобится помощь, просто скажи.",
                    "Думаю о том, что мы построим дальше."
            }
    };

    private static final String[] NOT_OWNER = {
            "Ой, я уже с другом. Извини!",
            "Я уже с другим человеком. Прости."
    };

    private static final String[] GIFT_COOLDOWN = {
            "Подожди немного, мне нужно передохнуть!",
            "Не сейчас. Дай мне минуту."
    };

    private static final String[] FOLLOW_ON = {
            "теперь идёт за тобой.",
            "теперь идёт за тобой."
    };

    private static final String[] FOLLOW_OFF = {
            "будет ждать здесь.",
            "будет ждать здесь."
    };

    private CompanionDialogue() {}

    public static int tier(int friendship) {
        return friendship >= 70 ? 2 : friendship >= 30 ? 1 : 0;
    }

    public static String greet(int character, int friendship, RandomSource random) {
        return pick(GREET[character][tier(friendship)], random);
    }

    public static String giftThanks(int character, int giftIndex) {
        return GIFT_THANKS[character][giftIndex];
    }

    public static String idle(int character, RandomSource random) {
        return pick(IDLE[character], random);
    }

    public static String notOwner(int character) {
        return NOT_OWNER[character];
    }

    public static String giftCooldown(int character) {
        return GIFT_COOLDOWN[character];
    }

    public static String followChange(int character, boolean following) {
        return following ? FOLLOW_ON[character] : FOLLOW_OFF[character];
    }

    private static String pick(String[] lines, RandomSource random) {
        return lines[random.nextInt(lines.length)];
    }
}
