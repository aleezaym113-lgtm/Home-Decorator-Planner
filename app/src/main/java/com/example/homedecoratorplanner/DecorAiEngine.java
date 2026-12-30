package com.example.homedecoratorplanner;

import java.util.Locale;

public class DecorAiEngine {

    public static class AiRecommendation {
        public String styleName;
        public String colorPalette;
        public String furnitureSuggestion;
        public String budgetAllocation;
        public String aiAdvice;
        public int matchScore;
    }

    public static AiRecommendation generatePlan(String roomType, String stylePreference, double budget) {
        AiRecommendation rec = new AiRecommendation();

        if (stylePreference.equalsIgnoreCase("Bohemian")) {
            rec.styleName = "Warm Bohemian Oasis";
            rec.colorPalette = "Terracotta, Warm Amber, Sage Green & Rattan Accent";
            rec.furnitureSuggestion = "Low seating sofa, woven jute rug, hanging ceramic planters, & brass floor lamp";
            rec.matchScore = 96;
        } else if (stylePreference.equalsIgnoreCase("Scandinavian")) {
            rec.styleName = "Minimalist Nordic Sanctuary";
            rec.colorPalette = "Soft Off-White, Muted Ash Wood, Charcoal & Warm Beige";
            rec.furnitureSuggestion = "Light oak bed/sofa frame, floating wooden shelves, linen drapes, & matte ceramic vase";
            rec.matchScore = 94;
        } else if (stylePreference.equalsIgnoreCase("Industrial")) {
            rec.styleName = "Modern Urban Industrial";
            rec.colorPalette = "Matte Black Steel, Exposed Brick, Vintage Cognac Leather & Slate Gray";
            rec.furnitureSuggestion = "Leather sectional sofa, reclaimed wood coffee table, metal book rack, & Edison bulb lamps";
            rec.matchScore = 92;
        } else {
            rec.styleName = "Contemporary Elegance";
            rec.colorPalette = "Navy Blue, Brushed Gold accents, Emerald Green & Crisp White";
            rec.furnitureSuggestion = "Velvet upholstered chair, marble top coffee table, abstract wall art, & recessed LED strip lighting";
            rec.matchScore = 98;
        }

        rec.budgetAllocation = String.format(Locale.US,
                "Furniture: $%.2f (60%%)\nDecor & Lighting: $%.2f (25%%)\nPaint & Textiles: $%.2f (15%%)",
                budget * 0.60, budget * 0.25, budget * 0.15);

        rec.aiAdvice = String.format(Locale.US,
                "AI Recommendation for %s: Focus on multi-functional furniture to maximize space. Use layered ambient lighting and natural texture contrast to enhance perceived room depth.",
                roomType);

        return rec;
    }
}
