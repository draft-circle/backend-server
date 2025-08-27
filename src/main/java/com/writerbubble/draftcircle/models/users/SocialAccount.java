package com.writerbubble.draftcircle.models.users;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Embeddable
public class SocialAccount {
    // Getters and Setters
    @Column(name = "twitter_handle")
    private String twitterHandle;

    @Column(name = "instagram_handle")
    private String instagramHandle;

    @Column(name = "tumblr_handle")
    private String tumblrHandle;

    @Column(name = "ao3_username")
    private String ao3Username;

    @Setter
    @Pattern(
        regexp = "^(https?://)?([\\w-]+\\.)+[\\w-]+(:\\d+)?(/\\S*)?$",
        message = "Website must be a valid URL"
    )
    @Column(name = "website_url")
    private String websiteUrl;

    // Constructors
    public SocialAccount() {}


    private String formatHandle(String baseUrl, String handle) {
        if (handle == null || handle.isBlank()) return null;
        return baseUrl + handle.replaceAll("^@", ""); // remove '@' if user types it
    }

    public void setTwitterHandle(String twitterHandle) { this.twitterHandle = formatHandle("https://twitter.com/", twitterHandle); }

    public void setInstagramHandle(String instagramHandle) { this.instagramHandle = formatHandle("https://instagram.com/", instagramHandle); }

    public void setTumblrHandle(String tumblrHandle) { this.tumblrHandle = formatHandle("https://tumblr.com/", tumblrHandle); }

    public void setAo3Username(String ao3Username) { this.ao3Username = formatHandle("https://archiveofourown.org/users/", ao3Username); }

}
