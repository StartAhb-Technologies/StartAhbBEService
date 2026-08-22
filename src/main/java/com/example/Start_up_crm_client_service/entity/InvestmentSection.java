package com.example.Start_up_crm_client_service.entity;



public enum InvestmentSection
{

    SECTION_80C("80C"),
    SECTION_80D("80D"),
    NPS("NPS"),
    HRA("HRA"),
    OTHER("OTHER");

    private final String value;
    InvestmentSection(String value)
    {
        this.value = value;
    }

    public String getValue()
    {
       return value;
    }




}
