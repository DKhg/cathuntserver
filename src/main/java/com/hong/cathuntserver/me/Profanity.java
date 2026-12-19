package com.hong.cathuntserver.me;

/**
 * 닉네임 금지어(욕설) 검사. 클라도 같은 목록으로 거르지만 최종 판정은 여기(서버)가 한다.
 * 공백·특수문자를 걷어낸 소문자 비교로 "ㅅ ㅂ", "f.u.c.k" 같은 단순 회피도 일부 잡는다.
 * 클라 Profanity.cs와 목록을 맞춘다(한쪽만 바꾸지 말 것).
 */
public final class Profanity {

    private Profanity() { }

    private static final String[] WORDS = {
        // 한글
        "시발", "씨발", "시팔", "씨팔", "씨바", "시바", "씨빠", "ㅅㅂ", "ㅆㅂ",
        "병신", "ㅂㅅ", "지랄", "ㅈㄹ", "좆", "존나", "졸라", "개새", "새끼", "ㅅㄲ",
        "엄창", "니미", "느금", "꺼져", "죽어", "창녀", "걸레", "보지", "자지",
        // 영어
        "fuck", "shit", "bitch", "asshole", "bastard", "dick", "pussy", "cunt",
        "nigger", "nigga", "fag", "slut", "whore", "sex", "porn", "penis", "vagina",
    };

    /** 금지어가 들어 있으면 true. */
    public static boolean contains(String input) {
        if (input == null || input.isEmpty()) return false;
        String norm = normalize(input);
        if (norm.isEmpty()) return false;
        for (String w : WORDS) {
            String wn = normalize(w);
            if (!wn.isEmpty() && norm.contains(wn)) return true;
        }
        return false;
    }

    // 영문·숫자·한글(음절/자모)만 남기고 소문자화.
    private static String normalize(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            char lc = Character.toLowerCase(c);
            boolean keep =
                (lc >= 'a' && lc <= 'z') ||
                (lc >= '0' && lc <= '9') ||
                (c >= '가' && c <= '힣') ||   // 한글 음절
                (c >= 'ㄱ' && c <= 'ㅣ');     // 한글 자모
            if (keep) sb.append(lc);
        }
        return sb.toString();
    }
}
