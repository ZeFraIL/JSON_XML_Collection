package zeev.fraiman.json_xml_collection;

import androidx.annotation.NonNull;

public class Member {
    private String id;
    private String fullName;
    private String country;
    private String politicalGroup;
    private String nationalPoliticalGroup;

    public Member(String id, String fullName, String country, String politicalGroup, String nationalPoliticalGroup) {
        this.id = id != null ? id : "";
        this.fullName = fullName != null ? fullName : "";
        this.country = country != null ? country : "";
        this.politicalGroup = politicalGroup != null ? politicalGroup : "";
        this.nationalPoliticalGroup = nationalPoliticalGroup != null ? nationalPoliticalGroup : "";
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id != null ? id : "";
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName != null ? fullName : "";
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country != null ? country : "";
    }

    public String getPoliticalGroup() {
        return politicalGroup;
    }

    public void setPoliticalGroup(String politicalGroup) {
        this.politicalGroup = politicalGroup != null ? politicalGroup : "";
    }

    public String getNationalPoliticalGroup() {
        return nationalPoliticalGroup;
    }

    public void setNationalPoliticalGroup(String nationalPoliticalGroup) {
        this.nationalPoliticalGroup = nationalPoliticalGroup != null ? nationalPoliticalGroup : "";
    }

    @NonNull
    @Override
    public String toString() {
        return fullName + "\n" + country + "\n" + politicalGroup + "\n" + nationalPoliticalGroup;
    }
}
