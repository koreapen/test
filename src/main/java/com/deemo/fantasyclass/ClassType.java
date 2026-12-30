package com.deemo.fantasyclass;

import net.minecraft.item.Item;
import net.minecraft.item.Items;

public enum ClassType {
    WARRIOR("전사", "근접 전투의 강자", "강력한 근접 전투로 적을 압도합니다.",
            "힘 증가: 공격력 강화", "전투의 함성: 힘과 저항 효과", Items.IRON_SWORD,
            4, 5, 3),
    MAGE("마법사", "마법을 다루는 자", "마법과 신비한 힘을 사용하는 원거리 전문가입니다.",
            "집중: 채굴 및 시전 보조", "마력 폭발: 재생과 신속 효과", Items.ENCHANTED_BOOK,
            3, 4, 3),
    ROGUE("도적", "그림자 속의 사냥꾼", "빠른 움직임과 기습에 특화된 직업입니다.",
            "민첩: 이동 속도 증가", "그림자 질주: 신속과 투명화", Items.IRON_SWORD,
            3, 4, 5);

    public final String displayName;
    public final String subtitle;
    public final String description;
    public final String passive;
    public final String active;
    public final Item icon;
    public final int healthStars;
    public final int attackStars;
    public final int speedStars;

    ClassType(String displayName, String subtitle, String description,
              String passive, String active, Item icon,
              int healthStars, int attackStars, int speedStars) {
        this.displayName = displayName;
        this.subtitle = subtitle;
        this.description = description;
        this.passive = passive;
        this.active = active;
        this.icon = icon;
        this.healthStars = healthStars;
        this.attackStars = attackStars;
        this.speedStars = speedStars;
    }

    public static ClassType fromId(String id) {
        try {
            return valueOf(id);
        } catch (Exception ignored) {
            return null;
        }
    }
}
