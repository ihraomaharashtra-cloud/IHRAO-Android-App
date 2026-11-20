package com.ihrao.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.content.Intent;
import android.net.Uri;
import android.util.Base64;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.text.InputType;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.SetOptions;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.io.DataOutputStream;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import android.graphics.BitmapFactory;
public class MainActivity extends Activity {

    private LinearLayout layout;
    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private String currentRole = "member";
    private String selectedLanguage = "mr";
    private String cloudinaryCloudName = "grogdsqs";
    private String cloudinaryUploadPreset = "ihrao_members";
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private static final int PICK_IMAGE = 501;
    private static final int CREATE_LETTER_PDF = 502;
    private byte[] pendingLetterPdf;

  private static final String IHRAO_LOGO_BASE64 =
            "/9j/4AAQSkZJRgABAQAAAQABAAD/2wBDAAYEBAUEBAYFBQUGBgYHCQ4JCQgICRINDQoOFRIWFhUSFBQXGiEcFxgfGRQUHScdHyIj" +
            "JSUlFhwpLCgkKyEkJST/2wBDAQYGBgkICREJCREkGBQYJCQkJCQkJCQkJCQkJCQkJCQkJCQkJCQkJCQkJCQkJCQkJCQkJCQkJCQk" +
            "JCQkJCQkJCT/wAARCADwAPADASIAAhEBAxEB/8QAHQAAAgIDAQEBAAAAAAAAAAAAAAYFBwMECAIBCf/EAFIQAAEDAwIDBAYFBwcI" +
            "CQUAAAECAwQFBhEAIQcSMRNBUWEUIjJxgZEIFSNCoRYzUmKCscEkQ1NykpTRGCU0NVZjc6IXJjdEsrPC4fA2RVSE0v/EABoBAAID" +
            "AQEAAAAAAAAAAAAAAAQFAAIDAQb/xAA2EQABAgQDBgUEAgEFAQEAAAABAgMABBEhEjFBBRNRYXGBIpGhsdEUMsHwUuFCIzNisvFT" +
            "4v/aAAwDAQACEQMRAD8A6p0aNGpEg0aNGpEg0aNGpEg0aNGpEg0aNeHHm2UFxxaUISMlSjgD46kSPejS1K4gURt0sQnH6o+Ni1Aa" +
            "LuD5qHqj56w/Xl21D/QbdjwkHouoSd/7CAf36JEo7moU6294FM41WiTiPIE+0NedGdKf1ZeEv/SbkiRAeqYcIHHxWT+7XlVpTF7y" +
            "btriyf0HEND8E679OgZuDsD8Rz6hw5NnuQPzDdo0omyGAMrr9w+8zyNevyKKd2bjuFv/APc5v3g6m5a/n6GJvX//AJ+ohsyNGlP8" +
            "m69H3iXfOOO6THbdHzwDr7z3xB6LolUQO4hcdZ/eNc+nSftWD5j3FPWJ9Sofc2oeR9jX0hr0aVPy3kwNq1b1TgpHV5lIkNfNG4+W" +
            "pmk3JSK4jmp1QjyT3pQr1h70ncaquWcQMRFuOY8xaLtzTSzhCr8DY+RvElo0Zzo1hBEGjRo1IkGjRo1IkGjRo1IkGjRo1IkGjRo1" +
            "IkGjRo1IkGjRo1IkGtaoVKHSoypU6Q1HYQMlbigBqCq13rVMXSaBGFSqadnDnDEbzcX/AOkb61o9rsNLNYuWZ9Zy2klzneGGI4G5" +
            "5EdBjxOTopMuAAp00rkNT8dT2BgRUyVEpZFaZnQfPQdyI+quetV88tt03sYx2+sKgChB80N+0r44Gsb1oweX026aq7VCncmU4G46" +
            "Pc2CE/POtlu5G7koM+Ta0lp+SwFNtlaTjnAyNvA92q+j1mRxCsKq0qoq56zTSZCcpwVhJJ6eI3T8tMWJdw1KfAAQD/IV1PLpTpCy" +
            "YmG00xHeKIJT/E00FLV61POHyo3XRLdthVXgNNSYCFhpKYXKAVE4x4DfXqxbzavOmvywx6K4y6W1tc/NyjqDnzH7tUkqTKptmqSz" +
            "zO0uqcoUCf8AR5LagT8wM/Hy030IVC3Lkns0+I++xWKWJLIaSSA6UZG/QetzD4jRr+yWkMrFarqaEnQUqDzufKAZfbLy3kEiiKCo" +
            "A1NaEcrDzjSHEG5Gay9XlSXX6ExUDHUwMcoQc4HTw6Hx1N8a5iJdBosmG8VNPvFSFoVgKBSMa07b4RVOZQXGqtU5lPLqyv0JOCkq" +
            "HsqVvreRwrrc224dGqNWiITDkF1lSEqXhJG6T079/johb0i3MIcQoDAaWGYp6msYIZn3JdbS0E4xUVORr6AiE+5LslzrRYoNTLrV" +
            "WpsoJUSSC43ykAk95Gw89jq+aUf81wif6BvP9kaTb44XMXZIYmR5aYUpCA26st8wdAGxIz1GnJEZbVMTFbcHaIYDQWRtkJxnGle0" +
            "Jph5lsM2NSSOFaekNtmSkww+4XrigAPECvrFFx6+Jt01l+XdM6jMl1xbCmipaVHmwByjuxpqsq/Kz+StcqVWcMpuAkGNIcRy9oo5" +
            "ASfHfHz1lgcJn4dqVumyHo8qbLUlyO6kEcqk7jc9Mkn56hq9BuuNw6jUCVSpSnm5XKpbQDg7EDKclOe84+Gmzi5Sa/0kEfckXoLA" +
            "XIsDfI3hM03OSn+qsEeFRtU3JoAbkWzFod7YvxE21E16vmNTm1uKbSQThzG2w65znYeGvDUqxb4f5WHojk0eytvLD4PiDsT+OkS6" +
            "KOiNcVpW3UHOxpjUdpKio4SVEntDnxJ2z563rnYoLt0w6Q9R5dGfQ6lMGZTwg9uMgAlPhnv66E+iZxY2iQVVUKZAVtzPOmUGfXvY" +
            "cDoSoJok4syaX5DlXOHkU+6Lf3ptQTWYqf8Aus88roHgl0df2hrfpF6U+oyBAkoeptS74kscij/VPRQ92lap37UTf8O26MiPIbSQ" +
            "3KU4OquqiCOnKPx0xVp62qtOFv1VcVyWpIcQys4WM9ClXcdu450tdZVRO/TdQrUZ04kZe3WGbTyaq+nXZJpRWRPAHP36Qz6NJma9" +
            "Z26S/XaOnqknMuMnyP8AOAfPTNSazBrkJEyBIQ+yrbKeoPgR1B8joFxgoGIGqeI/PAwe1MBZwKFFcD+OIjd0aNGsIIg0aNGpEg0a" +
            "NGpEg0aNGpEg0aNfFEJSSSAAMknu1IkfFrS2kqUoJSkZJJwANJz9UqF7PLiUZ5cOjIJS9UUjC5HilnwHiv5a8PuvcQJa47S1s24w" +
            "vlcdScKnrHVKT/RjvPfpsYYbitIZZbQ002kJQhAwEgdwGjQkMXN1+398tOuQNTMmgsj/ALdOXPXpnBRqhblrSYlusPMRn3/zbAPr" +
            "KPio+J8T10hVy9qjanEJ9mpT26hSnwELYRghls93L3KHf4jTHxPsX8pIIqVPRyVWIOZBTsXUjfl947tKXDm3rfu236nAlx3RWcku" +
            "yHMlSd/VUnw36jqdN5JuWDJmXCVVsoUqQSfur+3hNPLmS8mVaATS6TWgIA+2mVYxx5TnC27FzY7Tsq3akjnbUzuCk7jB6ZTn5HUp" +
            "Y9Ml1u/Jl1M052n0p1KwlLowXioAHb37nu06WvQGbNttMKfUBJZZy4t1/Abb8hnoPfqOn3jLqEdbtFS1DpqCErq01JDYycDs0dVb" +
            "nqdtcXOF3GGk1JGErvcaW4nueAjqJJLGBTyqAHEEChIOt/4jsOJjLGs62bWpM2PUHW1wJD/pC0TVjs0KHQJGsjN4NyEIYtuhzqi2" +
            "gBCHEoDLAA6AKVjb3DWRi1KRTs1SsPrqkltPOqVOPMED9VHspHuGlykXHWmbseoaliFHnFUuEuoIK18p6IAChy9CQO7poVKd/iUS" +
            "VkXvYc6AXNunSClrMuUIACAbWoTyqTYX69YY+zvafup+j0lB7kIVIWPicDUbW4lQpDcZyp3fVFekPoYCYzbTIBUcZ6dBp3bCw2kO" +
            "KClgDmIGAT7tVbxWpKuaFFplIVJkuOKlOSFr51qSgElO5Jxvv3dBqsirfPBs0SOg9zeL7RQWWC4KqPU+wtDZ+RhKec3RcBHXmEsA" +
            "e/2caiKKw7VJ1QiQbwqzTkN7sk87zL3ajAPMBjp3anKNSaRUqFHlLp6I8eQhL6o4eJaBx4A8uNJ9jwKfIuKpKl0ttuHVlqk01Skg" +
            "ZShRB5cbp2IO3drRpRKHCpV08k8fW1ewjF1IS40EpoFf8lcPS9O5hs+r7yhbsVmm1BI+5Lilsn9pB/hoN1Vem/65tyUhsdX4ChIQ" +
            "PMgYUPlpnxhOB4barK7rlnvVSNbdJq7U+RKe5Xm2kBpbIBzy9oDsTgjprGWSZlWApHM0pQcbW84JnFCURjSpXIVrU8L38oZ5CLU4" +
            "hQuwW5HnBskhIUUOtH3bKTqKj8LadQXV1SkGTIqTCFeiolPZbSvBAzt3Z1KSKXb9zMNyJUf0San1e05+xksqHUcw3OPiDqNp9crN" +
            "MXKSw47cdNhull1YRyymiOuO50Dy31dtbgSUMLIGqTl55X7VjNxLKlBcwgEnJQz8s7d6QnReGvoVtVGu3LMk0+pNuKeQ42sEpx44" +
            "6lSvA+GtjhJQZdcqMi6qm6t51sFqO496xU5jHN54GBqy2JdFvKlrSgszojnquNLG6T4KSd0kajbjjTbas9yJalP5nGk8jaEHKm0n" +
            "qoA7qOijtN51KmF2Wo0vYJGo4jnAo2UyypEwi6ECtrlR0PAwmQOJc+0rhlUW45TdUjodI9LYHrNZ36d4GendpwepKJak3JaExluU" +
            "6OZaQcx5o8FgdFfrdRqHsGwIdHpKpFwNsvT6mORaJGDypO/Jv949T/7agqZfdVo8moxKVRoTdFoyiHYvMUvBHNgqBJ3OdztrR1pD" +
            "y1fSC6aAmwSrTLme0ZMurYbT9afCqpSLlSdc+Q7xZ9u3MxXUONqbXEnRzyyYbvttK/ik9xHXUzpOlQmLsgw7joUj0aopRzx5GPbH" +
            "e24O9OdvLu1LWzcaa4w60+yYtRins5UVR3bV4jxSeoOkjzAAK0ClMxqD8f8Ah5vWHzUIcNa5HRQ+eXccpvRo0aEgyDRo0akSDRo0" +
            "akSDSfXpT11VVVtwXFtwmMGpyWzg4PRlJ/SPf4DUld1cdpUFuPBAcqc5fo8Rv9c9VnySNzr7R6N+TtEVFhAPyQlTiluHBfeO5Uo+" +
            "Z0WyN2nenM5fPbTn0gJ871W5GQ+74768useK63UKbbjzNuRWfSWWuWO0dgkeQ7yB0Glax+KLFUJplwFMCps5SVOeohzHXr7KvLSb" +
            "TLyvlKqpJTU45XCWpcmFL5QW0535Qe4HbAPhrKzHd4sTWhKohp0rkDi6kwCG1t5+8kj1j3Ag/hp6jZiW21JmaEZ4gbi2oOY6QhXt" +
            "ZTjiFStQcsJFiK6EZHrFi2tfCbsq9QYhQHfq6LgImk7OK7xj8R5akqnPpNpw3ZS2m2e2cyG2UfaSHT3ADqo6wk0iwLdQ2y2UR2QE" +
            "Ntp3cfcPQDxUTrVotHfckKuO4ygTuUlplSvs4LfgM7c2OqtKVpaKi4kEIyA1NP2p4Q5Qp5KQ2oguZk0smv7QamMcW35tyvoqFzpC" +
            "GEnnYpSTltvwLv6avLoNb10U1+p016AHEQ6eWVF91IBVgDZKR0A2yT8BqNpvEOFXrqbotHHpDKELcfknZPq9Anx3I302uuIbbUtx" +
            "SUoSCVFRwAPPXHlPNLTjFNQOHb5vxjrCGHm1BtVa2J49+HS2giq+FNYYdLUKo0sIknnDM99Ry/g7pHN94eA0yXfRadUrkgSauUoh" +
            "tRHUhfOUqDpUnl5cb83UjGku/OKduWLS1U91xEx9Ty5SE9mFOrUpZUFJSdkAZ9tXhsDquYDXFrjM4qRSmV0GkPHeW6tSC4n/AIhH" +
            "Ov3JATpg6avGYBwVrrx4cOkL5dlW4EuRipS/TTn114xc8/ivRLQhJjVOrNPPN5AdmOJZWtPdlAysnHfyjOkGp/SYtqNUFzY6y9IL" +
            "YZ7RmGteEZzgFakjr5b6qbi5w4onDFEWmrrUisXHJAefwkIaYb8xuoqUemT0GdXNwA4IU6l24iv3RSo0yo1FIcaYlNBYjM9U7EY5" +
            "ldT5YGsVbhtG8pWvrBqWnFkIKjb96+sK7X0maPHgLp8eHUxFc5wWxHZxhRJIHr5A3O2t6D9JqgPKiJfacbTEILBdgjDRxy7FDngc" +
            "dNIv0gadCp/GZuLDiR40fs4n2TLYQjc77DbXSF88HbVvG3pVPRR6fAmOIyxLjx0oW04PZOUgZGeo8NdcebSEqUn7rxVMrWoSTbmY" +
            "hqPx6t6vNlhifDQ+tPKhSHQlaT49m6E59wJ1vRKJQ6jctHnQ3nZEtC3HpLzy+R9S+UchIOMpyCMAY31yfb9pU1u+3LTvVyTSlF0x" +
            "PSGiMR3s4SpQV1QfHbqDq0arwh4o8NEmRblRTcVLaPN6MAVKSB/ulHY+aDnV6NNHCg4ajzrb9FYzcaW5Qq8VCM+Rr+mhi8uIVVhN" +
            "QH4TNNbqdVLClIbDQWY6MbuKJ9kDu8dHDq35VDodOU1LLseUyHn2nPuLUMgoPuwCD79VRYPH2LUS/Ra+yqDKfSWHUPbLJxy+q4rc" +
            "kfor38D3avm35EJ6kxkQH+2YZbS0CdlDlGMKHcdYPlTMvuQLE3Odben7nFmEB2a3y7ECwypf1rr7CI+s2p28o1ajyBTqskfnUj7N" +
            "/wDVdT94efUayUC5vrF5ym1CP6DV44y7GUchY/TbP3kn8NaF/XdIs1NNmpjh+G68WpCR7WMZBB8djrLIYpV+Upio0uZ2cho88WY1" +
            "+cYX4KHh4pPXWQQsspU8PCbBXDkeXLy4RqXEJfUlg+MXKeNdRz5+fGMHEy2ZlzUJpNOUfS4jwkNthWO0wMYB7j4ar5gSrj4gwn4l" +
            "vy4fOhLVTakIJQsdFlXkR8ScatG2rgdnqeptTbTHq8PAfaHsuJ7nEeKT+HTUvOkLhw3pDbDkhTSCsNN45l47hnv1uxPOSySwU1zA" +
            "v/L0I1EDvyDU2oTCVECxIp/H1BzBjHSaVEolPap8FoNRmQQhGc4yc/x1EXNRpPbtV6jAJqsQYKOiZTXe0r+B7jpHc4sXDXKgim0O" +
            "hsxn3gSgy17kDqd8DuOt3hnddx1uv1GHUnmp8VlOVPtABDS84ASQBkHf5Z1Y7OmWQp9wiouQTUkG1+vWKjaUo+UyzYNDYECgBHDp" +
            "0ixaHWo1fpjU+KTyODCkK2U2obFKh3EHbW/pMmH8jriTU0erSKo4G5ifusPnZLvkFdD8DpzBzuNKn2wkhSPtOXx2/uGsu6pQKF/c" +
            "M/nof60g0aNGsIIg18UoJSSTgDcnX3S1fc55ulN0uGopmVV0RGiOqQfbV8E51o02XFhA1jJ50NIKzp+0jTt3NxVmXczwzHTzRKck" +
            "9zYPruD+sfwGoy9rgu+2qqmfCpzcuiIbAWhI5lZ71HG6fxGmafSJDVtLpVEebhvIYDLDigcIwMZ278d/jqiqnS6zQamlm7nayIaz" +
            "gvsPFYV5gnY+7Y6fbNZbmXSokUFgk5kcri/5hBtN92VZSgA1NyoWFedjb8UiSud2lX9NiVOgo5Ko8tLUqnunlLu+ygRsR3HHdvq8" +
            "mEtQKe2laWo7TDQ5gk4Q2AN8eQ0kWBY1rMGPcNHflTMpUGlv7BJ6H1cDcbjUrdbjlbqMW1o6ylD47eetP3I4Ps+9Z292dZz7qHlp" +
            "l26hCK55jj5aa6Rps9pcu2uZdAK10yyPDzrfTWIKp15Hor971BoriRiWqPFXsFqO3akeJ7vADUJxCrlbuKiUGFTo0l5NQjJkSOwb" +
            "JC1dOU47gcnHu018VLdmVi1GIVJjdqtmQ2Ust7YSAU7eQyNYY9y06w6DTrf9ITUKwhCWUxmVZPaKPQnuAJ9+2tpZxASh5pGJYJon" +
            "gALV73rqYwmml43GHl4UFIJVxUTenawGgtGHhjY7lnQ5FVq6kNS3m8FGRhhsbnJ8T3+7Vbcb+O5p7rlCoSkqlg4Wo4KY/modCvwS" +
            "dk9TvsJ/j7xWctemoo9MVz1WV6jaW9+VXQrx34OyR3q/q6W7f+is1VrLEmu1GVFueYfSOfPOhnO4QsfeJzknOc6HU9jX9TMnxK9I" +
            "PZl0obEuwPCPU84mOD/ASmdjHu67ZTNwVKZiQ2jtO2YbJ3ypX84r8Bq4rouGBZ1uTq1NKURYLBc5RtnHspHmTgD365Xp9H4vcDq7" +
            "HhU9K3oUyQhhoJPawpC1HCQc+wT8DqT41u8SpVOfpFbmszIy5AffYjtBCWSlntEpSepSRz9ScqbOh1sF1wEqBBgxLoQmgTeInhDb" +
            "E3jRxSmXLX0l6FGe9MlBW6Vrz9myPLbp4J89dhAYGMAe7Vb8Ardplt8OaexAlxJcmUPSpjjDiV/aKHsnH6IwPhqyM+Wh5pzGugyG" +
            "UbMIwprxjjz6Rv8A23t/8OH+/XR13cQfqySaJRIzs2sKeYjlwsKVFhqdICS8sdNt+XOTt0zrm76SjhZ40dqlBWUMRFBA6qI3x8dd" +
            "PWDQ5tMpMqRVm2UVCqS3KhIbbUVBsrxytknqUpAGfLRD9A02TwjFupWoCKQ4r8PZNwIvC5bmUymfQI7LER6nMloT1KwpKlpJV0Cg" +
            "nAPdqyeGlXvSHKpFs3OKe+4mjiW841zh5gBQQ2HCThSlb5wBjlOrCqdIh1eE/DlspcZf5e0T+lykEfiBrn3idxSd4a8ffrJTLkqD" +
            "9Utx5EZtQBWDzKTjO2QrH46zQpTw3dMh8RdSQ2cVYszibwWtziTFW6+ymBVgn7KoMJAVnwWPvj37+B1Qtl8Tavwout+2q5UI81iK" +
            "52HpbLvatgDolRHVP/Mj3ZGvlc4t8S+M8tdFtinyIcFw8qo8DOSn/evHGB8h79N9ofRJj/VL7l1VRf1i+0Q01DPqRlnopSj7ZB7t" +
            "holo7hOF456Zxg6gPHwDvFzzWKZxItVxlLmEvAFKtiWXBuD5+/oQdIvDWh160L3cpk6O6mLIZXlxOS05y7hQPTP+Oq74W3bWuE97" +
            "O2LcxVhtfZsLJJS4g7pCT3g9U+eU9+3Q7N40d+qOUp2WiPJwlTYcPKHkKGQpB6Hr79aBx1hpbLYxNqFenP2gJxhp15t51WFxJz48" +
            "veFeJVlXqJcynBDFwUKQtLKhsmQ1zH1T5KAx5HfTrQK2xcFLanMBSObKXGle00sbKQfMHSFwwtSp29dNdVLZcTGA7Np1Q2eyrII8" +
            "dtMD6k2vdaZTagKbWHAzISDszKx6qvLmGx88arOttFwstGoABT5VI/I8tYkg66ltL7wpUkK86BX4PK+kQ/GOhSqlAp78CElbzb/I" +
            "p8K5VNJVt/Zz1PdqOp96W9YFGbotEQqs1AAqeWwPUU5jclXeB5dw1aE6GzUYb0SSgLZfQW1p8QRg6pW4aNUmKi9Q6NbT8ekRlgPL" +
            "bPKqWOuVvHu8u7ROzXETDQlnvtTfOgPU+wFIG2o05KumaY+5VsqkdBl1Jh7su4kcR7bnM1OMhKuZTDyEA8hSd0kZ7x+8amLJqMhc" +
            "V+jT180+lL7BxR6ut4y258U/iDqtqDxKnUysU+is0unsU8LDbjEHLqgDtnmB3I6nT/cBNDuOmV9HqsPEU+b4cqj9mo+5W3x1hOyh" +
            "Qst4aBV0itctO/xG0jOJcbS7ixKR4VGlKg69j+Yb9GgdNGkUeggOlFsms39IeIyxRo4ZR4ds5uo+8JAHx02OLS22pajhKQST5aUr" +
            "EUPqB6rvnCqjIemrUe5JUeX/AJQNFMeFC19vP+gfOBH/ABOIb0zPb+yD2hbu+XWLsvL8kqVUTTWI7PbSHUkgrOAcbbnqNvfqHLNw" +
            "2LW6fS6zMRWqNUnex7N3KwckA7K3BGR5a+3IuhXZWEVy2rnYptWACVJkFTPPjYEKPQ428DqZtqy69U63DrV01dmemFvGaaWFp5u4" +
            "kgAefnr0QUhhkBdAkJukporFxBpx1rYR5tSVvvqLdSoqsoKqnDwIrw0peLAZYhUSm9ky2iNDioJCU7JQkbnVW125Kjb1vIuVghuo" +
            "VycHE86c8sZAPIj3Yx/a0736647SWaSyoh2qyERNuvITlZ/sg6WuNNEW7a0J+K39lT3QFJA9lsjlz8MDS/ZgQXUB2+M3rwHyr2hl" +
            "tYr3SyzbdptTifhPvGO/7+lm2KWaIHEv1hvn5mwSttIA5kjHfk4+Gl20rVftaJJvC4kGKmM0pyOh72wrBy4od2BkgHfTVZ1x0u0u" +
            "H1KkVl9LbikuKZRy8zi0lZxyjrjSD9Ja/EP2LTYsLtGxWAlfKrZXZ+0QfkkfHRaXVspVKtIokqIKuNCbeVoEDCJlxMy85VeEEJ4V" +
            "Av530iD4IW89xV4i1C/a01zwKa4BFaXuntPuJ8+RO5/WIOuoNJfBy002Zw7o9MKAiQtkSZO25dc9Y592QPhp10jmXd44TppHo2Ww" +
            "hAEI3EVxLtYs6myJJYiS6uFOBOOZa20KcbG/3edIzjy0w1a2IFZlpkSmgscnZuII2cAOU/EEq+CiO/UBfyhTa9aNdKkISxUTBeW5" +
            "jkS0+gpyfA86UYPidOw6aoSQBSOgAk1jjmdwOvWi3dWodozOV6C4HmWWpRYfcjL9haegUBuk77EeevRv3jvZJ7Kd9d8iNv5ZCD6f" +
            "7fKc/PXUN2Ww/VlxarSZCIVdp5KoshQyhaT7TLgHVtW2fA4I6a8W5erNWlKpFUjKpFeaGXKe+rPaAffaV0cR5jcd4GivqyR4kgxh" +
            "uaGgNI5x4UQqlxq4tLr13w2JDdNjJW+js+ySVDZoFPfvk/DXWg6DSPZkdiRfd7VNLWV+kx4IeAwkpbZSSj3hSjk+ennWEw5jUKCg" +
            "AjVlNBHw648+kVRZVRr9RvNslUI1FVHG2yS02n1vcVc4/Z11pX6o3Q6JUKq7jkhxnHz+ykn+Gqwu2x1T/o+SKc6jnnphfWi1d5kZ" +
            "7ZZ+JKhq8q5u1Yu0cfTiFO8M3Bap02tcNqLNp0SNESpgNvNx2whIdR6q8gd5Iz8dPOudvog3GX6RW7ecWcxnUS2knuSscqsfFI+e" +
            "uidZzCMDihF2VVQDFL/SX4eG4rYTc9NQU1aiDtCtHtLYzlQ96T6w+Ol2zEf9MFjR3mXG012mgoIJwHAD6yfLchQ/rY10NIYaksOM" +
            "PIS404koWlXRSSMEa5X4UOOcM+N1XtJ1ZTFU+pDeTsU9Un4oV+GmGz5lxAIQfEm4/f3OF20ZVt0f6gsc/wB9e0WdYFYum2HZdOrk" +
            "CeYLTDjyFvIJDKkJJxzdOU4x11rcNBJvSLdMWe8pSpnI8Fn7jpJ5VDwwQPlp3j3lSLqVUrcUt2FPKXYxYfGCo4Iyk9D4+OvHDGzH" +
            "rRozqZnL6bKc5nAk5CQNkjP4/HRb02EtOrWjA4rDTzrUQsYkyp1pDaytpOKp4VFKGJm0au5WaFHekDlltZYkp/RdQeVX7s/HS/xS" +
            "pcGTAjz6tUqhGp0dXK6xFTzdsT7OR0HvPjqRpY+qL3qcDozUmUz2h3doPUcA/wCU6k7rowuC3p1NOOZ9ohBPcsbpPzA0uQsMzSXA" +
            "aJND0Bz8rjtDRaFPyim1CqhUdSMvOx7xUlMv6JTFCBZNqAPrBAdey485jqcD/HGn+iTFcQLBdTL5UynkLYd5RjkdSdiB3b8p1XFL" +
            "Xc9aqFHp9Mpn1ZUqM042qWpBCVbfe2xv07851ZHDa1qnbFNlpqrza5MuQXyhs5Sg48fE6bbUQy2jEmgcBBF8Sjc68KUMJtkKfdcw" +
            "KqWyCDbCkWGnGtRE9Z9WXWrchS3fz3Z9m8PBxJ5VfiDqZ0q2j/IK7cVI6IRJTMaHgl1OTj9oHTVrzk0gJdOHI3HQ3j0kosqaGLMW" +
            "PUWPtEJes00+1KtIScKTFWEnzIwPxOtGc8i17CU4WUOJhQUp7Nfsr9UDB9+dfeJB5rYWx/8AkSY7Pvy6nWlxSiz5tnyYVMivSnnV" +
            "oSUNJyQkHJOPhouVQFBpCsiq/QU+TAk0tSS6tOaUW6mvwIX6LYNq3pQYtRXARTZMhBUpuE8cI3IGxz4aZbKsOPZXpgYmPSRJKcdo" +
            "MFAGdtuvXSeOCbLUNuSzXpMJ0tpU52iRhKsb7gjv072FTlUu30R1VZNW+1WfSUrKgRnGAST0xo2efBbUGnypJP2kG2uZrAWzpejq" +
            "S6wEqA+4EX0yFM416q6l++YKXDlmlwHpq/JSjyj8ArW3RLmo95UV6RHIdj8pRIZdG6BjcKHu1owo31pdN1JUTj0diGD4ZbUT+KtV" +
            "RwxqEmgXw3TnMhuStUOQ2RsTvj8R+J11qRS+ysg0U2lJHQgqPvHHZ9Uu8gEVS4pQPYhI9o8waLUuJlzKcYaLFOaUGwsD7OOwnZKE" +
            "+eO7x0r8ZYzdc40WxarKf5KwqPHCPBJcwf8AlSNdRIep1McjwEqjRlPEhlhOE8+Bk4A1yDxSuh61ePLlfRGbkuU5xt1LLpISohJw" +
            "CR79aGeXNKolNEpFh+YtLbPRKVJViWo3P49Y7KSlKQAkAAbAeGvuuV/8sWt/7L0v+8L0f5Yta/2Xpf8AeF6VfQvcPWHP1CIevpSX" +
            "K9b1v276OEKdNVRKCFeyvsRzAHyyRqzrFvKFfVrwa7CW2Q+2O2bQrm7F3HrIPmDrjfitxjn8WBTRMpsaCmB2hSlhxSucqxuc+GNN" +
            "fA7jdFs6sMUWpMohUSU2ht1YcKktyAAO3IxkBQACgNu/W65RW5FvEIyS+N4ToY6866irgtilXPDEaqRQ6EHnadSSl1lXcpCxuk+Y" +
            "1JMvtyGkPMuIcacSFIWg5SoHoQe8ayaWg0ygsgGKzpkSp8IxLMlt+uW/KkrlSKigFU2MtXVTyf5xAAHrJwQBuNWJBnxalDamQpDU" +
            "mM8kLbeaUFJWD3gjWcpB69NKL/DKkIkOyKRMq1CU8oqdRS5ZaaWo9T2ZykE+IA1oSFXVnFAkpsnKNfjLUWYXDqrtKVl6U2mOyyk/" +
            "aPqUoDkQOqlEZ2GsMOz5l4spmXl27URaQI9CZeUhphGNu2KSO0cI6jPKOgHfqZo3D+iUecmpFMqo1JIwmbUX1SHUD9Uq2R+yBqK4" +
            "yXwvh9YNQrEZSBNVyx4vNuO1XtnHfgZPw11JJohGccIzUqIGRw9pPCatG9LUp6moSGVM1WntrKsxyQS62Cc8yCMlPeM9+rTYfblM" +
            "NvsrC23UhaFD7ySMg6/PuFek1Fxis1RUmroWtSno0qW4Evgg+qpSSDjfVus/S/q8dpDLVq0pDbaQhCUvrwkDoBox6SdNKXMYNvpF" +
            "dI6q6DXLnHtj8nOOVvVtv1EzG2C4R3lKy2r/AJSNY/8ALErf+y9M/vC9V/xK4uTOKlXo8yVTI0BynkoT2DhVzhSgd8+GNWlZZ1tz" +
            "EoWjkw6haMIjobiXZk1b0e7KM2tTi0IckJZ3UhYAw4APx09Qr1iM2XFuGqLLAW0CtOPWU50KQPEkHWtHvmmUWTR6LPUWnJUVC0vH" +
            "2EknAB8M466ROOtQdXWYFP5sMNMF7lHQqUSM/IaOZbcnVNSryaAVIV/xGkJHnW5FLs2wqpNAU/8AI6w6zqwxUlWndEZKkNOyCwoK" +
            "6pS6kpwceCgNO/v1W66a9S+EMEPJKXooZlYPVJ7UK/cdWOlQWkKHQjOlk4hIAwZAqA6A1HvDeQWok48yEqPUih9opK5KPV7UupiL" +
            "Gup+DFn9o+l51akttYJPKRk57vnqT4e3pcVTuoUuRP8AranpSrmkoYwAQNjnAIGdt9ZLxoNIqXESKxW6pJcEvkTHhM5PJtglSjsl" +
            "JI7tzpjoN42fCqYtmkqRHWlZbSENYbWsd3N3nzOnDzwXKgbvGopqThoBzrStvK0IpdgtzZO8wJCqAYiSeVK0ofO8bzh9D4ixF9BP" +
            "pzjZ81NrCh+Cjps0p3F9ldNryPGQ8znyU0f8NNmvPTF0tq5exI9o9JLWW4ngr3APvCtxD/1VA8PrOL/5g184g1uoW9bcioUxpLkl" +
            "C0pHMgrCQTucDw194j5Tb7Tw/mJsZz5Op/x1LViqw6JTn6hPWURmRlagkq2Jx0Hv1u0aJaOHF4jbjlaMHASt4YsPhF+Gd+0c91ir" +
            "y7hpXp1RukyZJcSn6vCVJ5QTue5O3lq+7Wo8Kg0ONAp7inI6E8yVFQUSTudx5nVVXTdvDis86hRZbj5/noyEsK9/Xf4jTvwmlRZN" +
            "ntJhpeSyy842A8QVdc7kbd+nW1sapVJwFAByIAFxyplzGsJNjYETik4wskZgkmx58eR0jdtT1q7dKu/09A+AaTqPqthQmbwZu5Dy" +
            "WG44U/Kax7SkpOFD+Pu19i1UUCZesxTSnRGdbk9mDgqBaHf8Naqr7pt7WnWI9OLjU/0Nz+Sue2fV+7j2vhoBKHwsuN1CSEpJ5FIz" +
            "g9S5ctBp2hUCpQHMKOXxCBQa9Ou7ijT6gtSt5GW0A7NNAHb5ddKV/wASPA+k3SDOYaeiypEfmQ8gKQsKJRuDsd9W/wAJbCeoTaq3" +
            "VG+zlvt8rLSurSD1J8CfwGq0+lXTHaXXLbu2KPzSwgrH6SSFp/cdGzsw05Nblj7QnDA+ypZ1uX3r/wBylVvzi/vyKtf/AGco/wDc" +
            "2/8ADR+RVsf7OUf+5t/4a3KLVGa3SYVUjqCmZjCH0EeCkg/x1va87iUNY9GEpN6RzH9LO2qbSoduS6dTYkNKnH2nPR2Ut8xwkjPK" +
            "BnodWbwbt63K3wtt2XIoVKkPLiBDi3IqFKWpJKSSSNztqM+lLQlVThgqahPMumS2pG36JyhX/iHy1h+ilWxUeGzlOKsuU2a43jwQ" +
            "v1x+JPy0YpRVLA8DA4SA9TjDUm2bjsl9X5IKj1CjKWFGjTHChUffcR3egSf0VZAxtrIviHW42HplgV9qKhBD7iFNOKbWOuEhWVIx" +
            "n1h8tPJ27tI11VA3jPNm0d1S2ucfXMto+rGZ6lnmH84vpgbhOScbaGSrEfEI1UMI8Jhjta5oN30ZmsUwSPQ3yezU80WyoA4yAd8b" +
            "bHUvrFFjsxI7ceO0hplpIQ22gYSlIGAAPDWlXbipVtQzLq05mG10Tzn1lnwSkbqPkATrPM2jStBeJBxaG0KWtQQlIJUpRwAPE6Qa" +
            "dGj8Sq+K7NjNyLbp3OzTWn0BSJjp2XIKT1SAOVHxPeNe3IdX4kqSKjHkUe185MNz1JVSHd2gH5tr9X2ld+BtphuupMWrZ1UqCEoZ" +
            "ZgQnFoQkYSnlQQkAd2+Bq48NhmYoTiuco5K4V06HcPH9LZhx3YJmzHuwU2C3yJC8Dl6Y6a63/Im1/wDZyj/3Nv8Aw1zR9EmjLn3v" +
            "Va04CRDhlHMf6RxX+CVa6x0VPKIcwg5CMpdIw1IiFNlWvj/6co/9zb/w1zj9JWlUxm/rTo9Kp0SIpxAU4mMylvm53QBnAGfZOupz" +
            "01y7W88QfpQtsNfaxaStDZI3A7IZP/Oo65JE7zEcgI5MgBFAIcOMtKdivUWaAeyXEDHNjYKTvj8dTtl0aDxEi0usVVxT0ikpMR1k" +
            "jIe5TlClH3H46sC5bbh3RR3abMThChlCx7Tah0UNJNoxUcKaZVVXDKaQ27IHo/ZnmU+AnqlPXO+mrc9vZININHUm1MyDnTsb9Kwg" +
            "c2fuZ4uuCrShU1yBGVe49aQ138n/AKk1geEZR+WpqErmhx1d5aQT8hpAnXsxeNh3BIjRHo7bQEdJdIJXzEb7dOurBjI7OO0j9FCR" +
            "8hpS+0tpoNuChCj7Jh1LvIeeLjZqCke6oqq+ZUq1L2k1tVKVOblwgzGexkMO4xnp1H8dQ1EtSqts21GTSVJkSJn1g/LUghTSEqAC" +
            "Se7IGceemerVupzr3nFNSESjW8lD0hrmwXzjJGO/PTfbWjbfEG6Ztbpsqc0wKRVpKo7DYSApOO8d+225676fNqfTLjABUJFbn+Jo" +
            "KcaXpHnHUy6pk41KoVGlhbxDEa8K2rDrdu1Wtkgf/cx/5a9NelO5iV3DazA75rjnwS0r/HTZrzT/APtt9D7mPUMf7rvUf9RC9f8A" +
            "HVJs6qoQMrQwXU+9JCv4a2XVw6lb/bTWkyIbscOuIUnmCk8vN079ScuOmXFejrGUuoUg+4jGlqw3jItONFf9ZyLzwnQfFCinHyA1" +
            "ZB/0a/xV7j+oqoUmKfyT7H/9RSlauikV6sNtuQBT6IwrKY8NpIdd/rHbc/hq3eHd1QK9Efh02kuU2NCCQ2lXRYOd9vdpVq13Qrau" +
            "OXTqRZ0N2LTsGU6ln1wnbKgcbDfv1IcOplfuK4JdyTFCPSXEKYYZPqpI5tgkeWNz3k69FPpDkriKMKQARVXHkNSOMea2cotTeELx" +
            "KJINE6DmcgDwidVDadvWsU6QnLNUpjaiPHlKkH8CNUbVKfVLHuNTXM4xKiuc7Lo25052UPEEavm5j9X3Hb9W6I7ZcF0+CXB6uf2k" +
            "j563bmtGk3bFDFRYJWj828g4W2fI/wANCyG0hKkFwVQsAHtb2gzaGyjNhQbNFoUSOhv75Ql8RL1dVYVOfhrLbtYSApSTulOMrA+O" +
            "2lt2jO8TuCk6kLy7OpqiIyjuSUgKQP8A0+7TJe9mUKiWOw1Omy1CmpcTEVkZWtZyEkY8fdrxwHZWKLU3FD7NyQlKfAkJ3/eNbHcj" +
            "ZynGR9q86Z3+IxQZg7TSh45oy4Wr/wBohfou3r9c2c7bUxeJ9EWUBCtlFlRPLt+qcp+Wrs1zFxJpNQ4IcUI1/UVhS6PPcKZjKPZ9" +
            "b20Hw5vaHmNdF0Ov0+4qNFrNNkoehSWw6h0HbHfnwI7/AHaSTKBXeJyVHpGFWwnMRhu6gt3PbNUoroBTOirZBPcSNj8Dg65j+izX" +
            "nbc4hVK15pLZntKb5FbYfZJ2+XN8tW3xD+kbatkrcgww5Wamkfmo55WkH9Zw7fLOuT7juGp1e5ZN3NRV0lye+t5tcXnQhK8etyK7" +
            "zvvjx0RKsrUhSVCgMZPOAKCk5iOznZtT4hTpMOkzHqbbkVxTEiewcPznEnCm2VfcQDsVjcnIHTOmSPEotlUFxLDTFPpkNtTrhGwS" +
            "AMqUo9SfEnc6X+Eddo1R4b0d6luoRFixkMuhbgJZWkesFq2HNvk+/WnUQ3xblfVzaVqs+Oo+lPglIqjo6NoI3LSTuVD2iABtnQRF" +
            "8JsB++cbA2rqYoq7vpVXTU5rrNvsx6VTuchDgQFyFoz1yrZJI8BtqbtLj7w7ps5M6oW5XHaketSmPJmOj3Ekco8kgaQ+N9q0W2OK" +
            "yKNR4DcOnluKewQTglXtdTnfXRc/6OPDSoIOKCqKoj2o0hxJHwJI0e5uEITYgHh+YHSHFKN8olra41WFda0twLhitvr6MSiWVk+G" +
            "FYz8DpO+lPdaKTw8bpLLg7asvpbHKerSPWUfdnlHx1A3B9D+kvhS6BcMuKs+y3MbDqf7ScEfjrnm4adVo1cftxyc9V10xxyO32C1" +
            "uoHL7XZg7gbb7d2qy7DSlhSFZaGLOOLCcKhnHVH0W7YVROHJqbyOV+sPl/pv2afVR+4n46uXXOXDD6T1CiU6DQbipZpKIjSIzcmM" +
            "CtkBIAHMn2k/jroWHOjT4rcuK8h5h1IWhxPRSSMg6FmUrCypYzjdlSSkBMQt/wB3R7HtGpV6QR/JmT2SSfzjp2Qke841z1wcgzLf" +
            "syv8QpalCo1RwsRXVe1lSjzLHxKj8Brb4oV2Xxy4iwrFt5wrotNdKpchv2FrGyl57wkZSnxJJ1ZnE+3WaLw3hU+nNBuLT3Wk8qeg" +
            "Tgpz8yNMJBtKXG215rIr0/uFm03Fblxbf+IP7+YnuHV4mv2oqbUHU+kQuZEhfiEjIUfeP3apiu1SqX/c63GGXX3HV8kdhO/ZozsP" +
            "LxJ05cF4SKrTbhp0hTgjyENoXyKwcHmBwe7bVn2/aVGthkt0uEhkq9tw+stfvUd9HKmGdmTT2BNVacACKwqRKzG1ZVnGqiRnxJBp" +
            "ClJtpFt2ZSrfSQp+bPjpeUPvKKgpfwATj4asXSvVP843xSIQ3bp7Dk5z+sr1EfvVqarNTRRqTKqC0KcTHaLnInqrHQD36TTClu4A" +
            "bqVU9yf6EPJVCGcZTZKaDskfJMUvXE0C6L0ms1WRJoEkvFpS1Iy3ISk4STnHISAOuRqxKdw7gRbhh1duUpcaEwluHGHsoIGOfOdy" +
            "ck/HVXyZk2563U6lJtCbPE1KUMo9dJjgDAIUB120+8IqVcVKYmtVhEqPDHKIzD5zy9ckd4HTT3aKVty4wuYaADDUHOlaa2yvplaP" +
            "PbMLbsyQpvFUk4qEZVIrpfO2ud4n538q4gUhkbiJDkSFeRUUoH8dNmlW3/8AOF53BP6ojJZgNnzSOdf4qGmrXm5qxSjgB63/ADHp" +
            "5S4Wvio+lvxBpSow+qrxrVKV6rcwJqLA7jn1XAPiAfjpt0qXwhVNcp1ytgk013lkY6mO56q/lsfhqSviUW/5CnfMetu8Sb8IDv8A" +
            "E17ZH0v2hTvag3MzdciVbEXtEVWIGZRKU8owcHOdhkY/HUGxYVWoUJNSrFdWGqSEviFEUXVtgHI2JAAz/HVlXxDnVG1ZSqTLdZko" +
            "QH2lMqwVgb8uR3Eaqp6/4ESts1xhsy1VKB2FThbpBcAxnJHf116HZ70w8yEtgWsbXNMqk5VFQDyjzm0mJZh8qdJvcXsK50AuaGhI" +
            "5xadTDN7WWp6Ao5ksh+OT1Q4k8yR7woY1G1PiJ9VWxS699XLlsySG5AQvlLK8bg7fpAjUdwZ+tmKVLjTID8eD2naxFujGx6pGd/A" +
            "51IKpUVisVO156M0ytJVKi+CHP5xI884UPjpeplpp5TC/ElJrnprlqBQ9jDFLzrrKJhvwqWKZa6Z6E1HcRpuXjbHEijyKIqQqFJk" +
            "pw2iSnGFjcEHod9NNuUWPaFttQkKBTGbLjrnTnVjKlaoC7bJqloTFIktLcilX2UpA9VY7s+B8tWFY17P1+0KvR5i1OT4kJwtLO5d" +
            "b5SBnzGw+WmE9s0CXC5VdWiQSOGlYXSG1CZgpm0UdAIB40vT+4y27cUDizTapbNwx2lF0LU2MY5mydsfrJ23+OqdqlHvfgrTbjpr" +
            "E+WqiNFiVDWk/ZrJfQCFeBKdlDoc6mLDqC6beFJfQcZkJbV5pV6p/fq4+NdLZrHDSuQlAF51g9htupxJC0ge/l1TacumUmQ2geBV" +
            "DTgdYI2NOKm5YrcPiTavEaRTLNVtK4LidqlXgRqxFQ9FqUMSFq+xiyFhD7WM4V2TpBCTkAE7asbjVZsDiBw0lt2+mO7Iorq3I6Iy" +
            "RgLbylxoAdDjO3iBrkSn1DmhGnvLCE5Uth1XRtShhST+qrb3EA+Ouk/o18Qo5g1ikVuU3FfQ4mXzvKCQSQlCzk+JCVZ/WOgplkoA" +
            "cTpDVpYJwK1iA+jhTKLUXZ1p3XSH01FkidGjzFOoQ62cBWWiQkkEA7jofLXTzTLbDaGmW0NtoASlCBgJHgB3a4wq103Dwl4jux5i" +
            "UVVmBLXJhGQok9kskgtuDcJUDgjdPXbXRnDLjlbPEoiHHK6fVgnmMGQRlWOpQror9/loecaWTvBcGN2FpHhOcUF9I3/tvb/4UP8A" +
            "eNdhJ9ke7XHn0jf+29v/AIcP9+uqrpu2jWTRnKvXJqIsVGACd1LV3JSkbk+WuTAJbaA4fEdZNFLJiB4xX63w+sWdU0rSJzyfRoaT" +
            "1U6oYB/ZGVfDVP8A0VuH8w1OfedWivNlKCxDL6CkuKXutwZ6jG2fM6UeKvHxN6VNpyjUZthEQKRGlTPtXEZ6rQ37CFHbc5I7satq" +
            "xbjb4ccHXjXKql6vlh2oLiuPc7yFOnDYUM5TuU9fPw1puVtM4aeJRim8SpzEchCzxmrViR7hg1KnUSmTJwiPyvS2kkFb6V9mykpG" +
            "Eq+0BJ5gchOlWn1i66vUJloUOqTpMuFQ1xnSh8kLlOOoU8onyKyjPcE7arFdZcaeE905dbSlMRsjoUg4cI8iSoDvJ1dX0Q6Vz1iv" +
            "Vp4g/ZIitlXVaiedePcAnPv0UtsMtVN6RgFFxXCsPlvWjC4E8PH32+R6uTMIW+R1cI2A/VSMnHl56ZLCnfl5YT8GquqfdBXGecJy" +
            "o96Ve8ZHy1E8e1OiDSEgHsi64T/WwMfx1E8Pfr6BYdYlUOIt+XIkpbZ5cZSAn1lgHrjOPfolEqHJAP1AWpQocqXp5awodm1I2kpi" +
            "hKAk1GdbV8zlDDQ3qFwhpb8SpVFEmoPulxTcdPMspGyRju28fHUpaPE6Pd9WdgxaXJYbabLin3FghIHiB0zqroHC+7q5MK5UNcbt" +
            "FZcflr38zjqTqxnrfj2fb7Ft0Y81TrC+xXIx65Tj7Rw+ASnOB567OsSlwpe8dVrWw4m2gEUkJicsUo3bKdKXPAX1J1iZswGpyapc" +
            "SwcT3+zjk/0DfqpPxOTqD4pTp02fRrYpUj0eVNd7UuBZTygdNx3Zyfhp1BgW1Rkha0R4UJoJ5ldEpAxqpbxuW1b5mxlxalJpdQjE" +
            "pZlPNENKGcgEg5Tv36D2egvTO+CThHKoFqJr0tB20lhiU3BUMZzFaE3qqnW8bD11cQLACfryO3UYIUEB5as58gsb5941aDNYCaCm" +
            "ry2TFAj+kONqOSgcucE6rqBYV3V2XBFz1luVSoqw8lKHOftfDuHXxPdpuvMmpKp9ts+1UnR22Pux0br+eyfjqToYcWhCcOK5UU1p" +
            "T5pUmKyKn2m3FqxYbBIVStfitAI3LAhOxbcZkSRiTOUqa748zh5sfAYGmPXxtCUISlICUpGAB3DX3SV1wuLKzrDxloNNpQNBBrFM" +
            "itTor0V9AW08gtrSe8EYOsujVASLiNCARQwpWbJejNSrdmqJl0pQbSpXV1g/m1/LY+Y0u1Rq2eHdwQlroQ7KoOKUuoOnnDCieiR3" +
            "Yz8tMt4wX4L8e56e2pcmACmQ0nq/GPtJ949oe7WauUinXzbSmAtLjElsOsPDfkVjKVD+Px01aeSFhxVcC7KoaX/bjyhQ4yooLSab" +
            "xF01Fajv5HzhJrnFSfWZv1RZUJyQ8TgySjO3ikHYDzOnGsUafXLfjF0Nxq1GCZDS0HKW3wOmf0T0PkdK1qzEcNbTkG4YceHIS8pL" +
            "PZEF2Z4f/D3ah7Pvm47m4gxudZYiPIVmLj1EtAE58z030e5KYgpUqkBDdTiJri/eEL25wJITNqKlu0GECmH945xZdBq8e5aR2r7C" +
            "UuAlmVGcAPZODZSSD+HkdbcSiUuBzmHT4scrBSotNJSVA9xwOmlS5ILbTkqu0smXEeBYqkeMvKlJTt2qMdHEfiNI9Vva87R7JKKm" +
            "3Uaa+nmiTHWgsOo9/wCkO8HQjGz1TNQwqldDUdu3tfjQx/aSJan1CK0/yFD36H3twrsI4ay6PxJgJZZW5S1P+kodAyEJT63IfAg4" +
            "Hnp54prfYtJyawAXIchmQARt6qu/y31U6+L14KXzCotJxvypYRj92p2j8WjW471Fullr0aYgsmWynlKMjGVJ8M9405mZCeK233QF" +
            "YKVpmRW8JZbaGz0tusMkpx1pXIGlteMc2cR7ZFv19T8Voil1EGVDV3BJPrN+9Csp+R79R1t3RLtypRpiEiQ2yoc7Kzs6j7zZP6JG" +
            "QR56uuv0j6rVKtq4YKZ0IL50oKikjwdaX90ke8HoQdLN/fRwuK2of1xQeetUpTYeKUpxJZSRn1kD2seKflqsy2lkipqlWR4iD5Ga" +
            "+pSQRRafuHOFtVasqqUCTT5xrcd5ClPU9RbQ6IijuWwoKBLR22xsdx35TadUZdJnx58F9ceXGcDrTqDgoUOh1rlJSohQII2IPdr6" +
            "egGswgC0HExaN9rr3Ey4qFeFNpbko1BhhlaWEKKWpDSuVaVkeyM4V/VUNaHG3iRNv+61pW6n0CnD0dhtonsyobLcHjlQOD4AaZOC" +
            "V7vW7w/4gRgvCmIIlxiT7DivsiR5+sn5apj36waQMdCPtsIupRpnnDRZU62KSqRUa0qc5Oax6C0zHS42hf8ASL5lDJHcnpnc56a9" +
            "V28mpVObptKZlNtds5JkyZbiVvTXVfecwAPV3AG+MnSrpssPhfc/EaX2VEgkx0qAdmPeqw171d58hk61UEp8ajFQCrwgQsNNSJ8p" +
            "DLSHH5DywhCE7qWonAA11hwLowoFUj0NohX1bDdcluJ3C5Lik8/wTgIH9XS3O4VQuDMSBJju/WFalpWlVQcTgR8AZDKfuk59o5Ph" +
            "jT/Y9sVyj2JPqNMaSKzUgC0HDgob7iM/eOSd/LXVhCpUukjxeFNeZoSeQFYAW+szQYQCcHiVTkKgDqaRMcVZFu1Sk/Vk6txYcxp1" +
            "LqBguKSehBSncZB1hoHEix7fpUemRJkgNMJxkx1ZUe9R8ydVO/Zl0rlrS9Rak4+tRKlFoq5j450z25wYrNQcS5V1Jp0bOVJyFOke" +
            "QGw+OiVyEk1Lht9+oF7EZ8hcwuRtCedmi6wwAo2uDlzNQItG374p9xR506O08zT4Y9eU+AlKjjJwPIfv1jtVh6sTn7pmtqQZKeyg" +
            "srG7MfPXyKjufLGouDS4teW1QqU32Vs01eH1p6TXQc8gPekHdR7ztqUuriBQrTkNQJy3u0dRuiOnJaT0BO+3lpCtnxlqWSaq0zIH" +
            "yczwyj0Db3gDs0oYU65Aq5chkOOekQ/GEmbaRdiyEusRpaPSW2znmxtgkdMHx0v3LW+H9as1ZjMsR57bQTHaQ1yPIX3A4G48dLce" +
            "pvUKrzZ9pOy6pSeXtJjchklHKo7pcB6/1tWLZVDsy52EV6FQksPIXhTbnMUIWPAZ5SNN1NJkmkFeIhJqCLGppZQ068ITJdVPvLCM" +
            "IKhQhVxQapIz6cYnOH7Emn2TTW6goocQyVHn25EZJAPuGNebObXWqhNul5JCJP8AJ4IP3Y6T7X7Ssn3Y14ul9ytTWLUgrKVSU9pO" +
            "dSfzMfO48iroPjpsjR2okduOygNtNJCEJHRIAwBpA+4QFLNlLv0Fa+p9Bzj0DLYKktg1S3bqaU9B6nlGTRo0aAhjBo0aNSJAQCME" +
            "AjSU1/1GrPojh5aFUXSWF/dhvnq2fBKjuPA7addatTpsWrwXoU1oPR3klK0Hv/8AfW7LoQSlV0nP5HMf1A77RWApFlDL4PI/3pED" +
            "cFjUe5qhDn1FpTjkXblCsJcT+iod4zqnnpFdrF91ePQWVNSJKlRQUp5SwykgdfujCRq16TUJVtz2rerbqnGl+rT56+jyf6NZ7lj8" +
            "dblz0ia7SKgq3vR4tUkpAU9ygKcAGMc3ccdD3abyc4qWVu1+IEUST9oBOfTj0pCedkkzSd434SDVQH3EgZdeHWsV5TK3H4ezY9t0" +
            "JlVbqL7w9PUFHlKunIgdAR3k/HyaaxQfqMPSGacmoUKSe0m0wp5iwo9XWh+9I+GvfD2wY9pR/SJZQ9V305cWTnswfup/ie/TZDgm" +
            "M/Jd9Ifd7dYXyOKyG9sYT4DVZycbDtWjXif5HjyppSLSUi4WQHbcAP8AEcOddQYr88JbRuOMifSJkhhl3dJZcC0e7CtwfLOpGi8K" +
            "rZttXpsnmmLa9YOS1DkR546fPUlPtiVTpjlVtl1EeS4eZ+E5tHknx/UV+sPjrPS7og1hxdMnsKg1DlIdgywMqHfynotPu1Vycmlt" +
            "+B0lGt7jr85dMos1JSiHP9RpKV6HQ9NO2fXOIa+JViVGIg1ybFWpvdtUdwKdHkOXO3v20pV3je/y+jW/BSw2kcqXpHrKwNtkjYfH" +
            "OpS6OCUWY6uTQZKYa1HJjujLefI9R+Okp/hFd7LnKmnNvDuU2+gg/M6b7Pa2apCd45ipoo0A7ZephPtJ3aiHFbprDXVIqT3/AKEJ" +
            "dxUKmX8889UlM06ruEqRUG2wltav0XkpG4/WAyO/OqirlDqFuVFyn1NgsvoweuUrSeikkbKSe4jXTlO4LXNMWPSvRYTfeVuBZHwT" +
            "nW3xN4T25+REekzKkpVcSs/VshwDPOereB0bJ8ehOdXnXZQLAllVJ0Fx1jTZhnAg/Vpokaqsel84oCwac9NtS/HW88rFJbUoDv8A" +
            "5QhX7knSRrqTgFwoccsCou1dLkY1pTzSmiMEthCm058sqWr4DSbwx4H11pVWrkmntvy6RKVFiRnwMOOoPrO4OysbcoOxJz3aAQ+g" +
            "rUKjMfEOVpUlGIpNuF4VLX4cswG2aldDK1LWkOMUvJSpSTuFPHqlJ/RG58tP0C7azSnkOU6auEhsBKGGAEsoSOiQjpj4acI98Uiu" +
            "vegX3RECQg9mZzKChxBH6QG//wA6aYk8FbbqbTcun1aaYzoCkFCkLSR5HGmyH5eUThm2zU60qD0/ax5p5uan145RwEDSuEjr81iD" +
            "g8VqZWExW7woyJSoq+0bfZGQFYxkoJ/9vLVo27d1JuhCjS1PrQgDJUwpCR5ZIxny1BUfg9bNLWlx9p6oLTuPSFer/ZGB89MdTrVI" +
            "taI2l5bbCT6rMZpOVrPghA3OkE+5KPEIlEKr6dhf8Q/2c1OMArnFpprx7m35iUUsIBKiAAMkk4A0oS6hKvZ9yn0h1cejJPJLqCdi" +
            "/wCLbR8PFXy16+rqteJC6whdMpHVNPSrD0gf71Q6D9UfHU8/Gb9BVTKdKbgOobAQGkpJaT3EJ8NBJCWTnVXmB8n0HODlqW+MiEeR" +
            "Vy5D1PIQs3bcP5IRqZb9AjsNTJh7GMHDhtlI25j47nUBTqxT6TOkRr5rtLqzylhLaExw72XmpYTt7u7TJclpU2/h2Mv0yLIp7nZJ" +
            "kBATz5AJxnYj+OkZPDubMkP0KJbohRO1HPVpiuZ0oHXlAON/AfHTWT+lUzhcVRWajaueYJ5aAVMJp76pL2JtOJOSRemWRSOepNI3" +
            "IvDa5UzplPjVJlm3qi72zrrShzON5yABjPQ48NP1QmQbKoceLBihTmzEOI37Tzh6D+JOtqbUYFpURsvrUGI6EstIG63SBhKUjvUd" +
            "aluUSZLnG4a6jlnuJKY0bOUwmj90frnvPw0E9NLfG8f+0aC2I/8AmZ0EHsyiJY7tj7zqb4R/7kNTnG3alAco8V1+a4H6pMX20t4d" +
            "6u5I/VSNhqd0aNK3HFOKKlZmGrTaW0hCchBo0aNUjSDRo0akSDRo0akSNKr0eFXIDsKcyHWXB06FJ7iD3EeOliPVZ1ovoptwOl+E" +
            "o8kSqEbeSHvBX63Q6dNYpcRidHcjyWW3mXByrQsZCh4HRDT2EYFiqfbmP28DPMFR3jZor35H9tpEVToK3ltVKoMR/rEIU32jKiU9" +
            "mTkAZ+GlK9HJ9bvCm2u1UHqbCWwqS+60vlW7gn1Qfh+OpVdMrFmErpKXarR+qoKlZfjj/dKPtJ/VPw17fi2zxGgJLgD5ZJAwS2/H" +
            "V3gjqn3HRrBDTm+zTcAgVw1yseHDyMAvgvNbgWXYkE0xUzuM68c+IiKsW4Vx13BDl1FydTaOv7Ka7uopwcpJ78Y1PBVtX5T0qQqN" +
            "PaG4Uk4cZP8A4knS7d1qOwLZi2zbEBxEedJSiS8k8xQnO6lHqc7fAahLFgPIr02rPvxY8e3kOQnkx2uRUgJBwpfcdh+Gi1MtOoVN" +
            "NqwkZcdBcDIqPlAiJh5laJR1GJJz4XvQE5hIhyFMua39qZNbrEMdI05XK8keCXR1/aGsjV+wIyg1WosyjO9P5U2ezJ8nE5SdL8C/" +
            "bomRW60ihxXqW+4Utx2nCZRQDgrA7xp1q9apdIpwlVV9tiKshOXU5BJ6DGhXmlJUEPIBJ/ib14WqK9u8FsPIUkrYWUpF/ELU4itD" +
            "Tv2iFui8ZNPpiZNvQBWlLB+0YWFoa8yEnJ1WFBtS4+IFyfWFZEthhCwp191BRgA7IbB/+DVrO2da1UbTORT4zYdSFpkRlFkkHcHK" +
            "SNePyIbbH8jr1ejJ7gmYVgf2gdEys81LNqS0KLP+RFx6n2ECzez35p1K3jiQL4Qbew9z1hkaaQyhLaByhIwANegkJzgYyc7eOlr8" +
            "kql3XfWwPPs//wCdH5FuOkiTc1feHekSAj/wgaWbprVz0MNt89o36iFri7Y7dThGtwW0ImsD7ZOQC8j+Kh+7UJwpuBVuxJsaY4/J" +
            "DqkqjwoqC84Fd5wNkg7dTp5etC0Kc+z9ZBD7zquVv6wkqcKz5BR3+Wvtw3hQ7DSmKqA8klvtA3EjgJCc4yTsBvps3OKclxJBJXXK" +
            "1MuGcJnZINzJnlKDdM71z45R7U/dtd9Vlhm34qv5x4h6SR5JHqpPvzrIzSaBZzS6rPk8z52cnzl87qj4Anp7k6i6vddclWPMrlPp" +
            "zlLeaKXG0v4WXGdsqHhsfw1GXpMVUItq3SmKudTGFh6SwlPNgKA9YjvxuNYNsOLIQaJSSQQOIFaE3z0uRBDsw2gFwVUoAEFWVCaV" +
            "AtSmZoAaaxN3Bd65tqS6raEuNLdikKcykqKU9/qnvxvv3Z1X7V5VJm5KRdL9KdZEtsMSXGMqalIzgEeCh4eWmyyI7dSvKsVimQnY" +
            "1DlR0t4da7NLzm2SE+HX56bbdtmDa0FyJEU4phTyn+V05DZPcnwA1rvmJMKaKKk8c6EXBI1B5eUYbiYnSl0LwgcMqpNlAHQjn5iN" +
            "ybCammNI5nuaMrtW0oWUBRx0V4j36jZ1zppFMYeqMZSKhI9VuAyrtHHF/opx19/Qa1pt1vVKQunWxHTPkpPK7LVtGje9X3j+qNSF" +
            "AtRqkvrqEyQuoVV4YdlvDcD9FA6IT5DS3AG0gvdhr/Q9eENC6XFES/c6f2fTjGpQ7dmTJ6K7cRQ5NA/k0RJy1CSfDxX4q+WmkbaN" +
            "GhXXVOGqv6EFMspaFB3Op6waNGjWcawaNGjUiQaNGjUiQaNGjUiQaNGjUiQaga1Z0GqyPTmVvU+pJHqzIp5V+5Q6KHkdT2jV23FN" +
            "nEg0MZuNIcGFYqITzVrht31a3ANSiJ/79T0ZWB4ra6/FOdbVMctyvR5xprkRwTklMoNeqtWxHrDqDg940zahavZ1FrLnbvww3JHS" +
            "SwotOj9pOD89Eh9tX3DCeI+PgjpAymHUfaQocFZ+fyD1hHVwvqxcpsJVViOU2nPc7LhaKZKUc2SjmG2DrWv2HXrjrr6UUN6RSqYw" +
            "sIStYbDjikn7QZ9rl8PLz03/AFBdFK/1XXm5zQ6MVNrmOPDtE4PzGvn5RV+B6tTtaSsDq7T3UvJ/snCtMUTjuMOApWRWmmeZpa55" +
            "Qrckmd2WiFIBpX/LLIVvYc4SqpUFSeCUIBRDi1NRTnrlLmP/AE6w21Uaq9e1BoFRW6h+kIeadIUeV5PLlCj47Y66cpN32pNZEaqs" +
            "uRkcwX2U6EtACh37jGfPWdqq2XKqyau3UKUZ6UdmH+2AVy+G51sJhSW1pUyblRFsioUHbP0jMyqVOIWl8eEJBFcwk1NuOXrETa0l" +
            "9297yaVKcCGijs+dRKW9juB3aUKM/IodZpc+oKXOQ/LUympQp5WH1KOMLbOdh4bas+Eu2IU+XUI8ynIkzcF9z0lJ7THTv1Hs02wK" +
            "XOFQbNGZkhRWF9un1VHvAzgHWbc0kFdUGhAGXBNPfr0i7kkohFHBVKic+Kqj06dYUeJzTlbvFumsQ5cx+NTyppMYZU26pWQo+AGB" +
            "pmpsmRfHD2XFlR3G6gWFxnUuIKSXUjYjPiQNSDl5WfGkrkJqUJclYAUthPaLUB0BKQSdAvdEn/VdDrU89xEYtIP7S8aot14tNoDZ" +
            "GClCbX1ztQxdDTKXnHFOg46ggXtpleojLbFLlizIlKrDIQ8IxjvI5gr1dwNx5Y1u29Q4trUVqmsyHHI7AJC31DOCcnyxqO7S9Kn+" +
            "ah02jNn77zhkOj9lOE/jr0iwmZig5X6lOrKxv2bq+zZB8m04HzzoRw/dvFgAmtBe/t6wa3bDumySBQFVre+nCPkm94ReMOjR3q1M" +
            "Tt2cQZQg/rOH1U/PWNNsVe4jz3LNDMU7imwVEII8HHOqvcMDTTEhRoDKWIjDTDSeiG0hIHwGs2sPqAj/AGRTmbn4Ha/ONvplOf76" +
            "qjgLD5Pe3KMEKDGp0ZEaIw2wwgYS22kJSPhrPo0aGJJNTBYAAoINGjRrkdg0aNGpEg0aNGpEg0aNGpEg0aNGpEg0aNGpEg0aNGpE" +
            "g0aNGpEg0YGjRqRI+KQlYwpIUPAjOtN6hUqTntqZCcz+mwk/w1u6NWSopyMVUhKvuFYiDZ9uk5NCpn92R/hr23a1BZOW6LTUnyjI" +
            "/wANSmjV9+5/I+cZ/TtD/EeQjCzCix9mYzLX9RAH7tZsaNGsySbmNQALCDRo0a5HYNGjRqRINGjRqRINGjRqRINGjRqRINGjRqRI" +
            "/9k=";

 private static final String PRESIDENT_SIGNATURE_BASE64 =
            "iVBORw0KGgoAAAANSUhEUgAAARcAAACWCAYAAAD0SMwdAADWlklEQVR42uy9Z7xd1X0m/Ky1dj+9n3P7vWoIBEjogoRouoAAY8dx" +
            "4jGxJ71nMnkzJe9MZlLGJomTdzLJJDOZSe/Vo4wdtwiQBFeAEBJcIYH6lXR7O73uvvda7wchDBg72MGJsfX8fveDtnZZZ629n/Xv" +
            "f4JruIZ/JuybnlaVmrhZjboX77rppubX2/geO/zK7ZSJJIMEBnpu4vbNc291nhCCHDy68GNg7OKe2wYOXlvZK6DXpuAa/rmQrNWo" +
            "R8nK6vkbO1+P49OYvAqIBidy01aZ+aXOe/pEdT0hbKskUPty93vyuTPDU1NTxjfL+krXXvFr+OfCrl27bABLX+vnHDlyRLd46TsE" +
            "Zcf37Bo6dfX4woLQlwAMABgeprYQ4o0XOmtLCrA0MbE1+HL3Jxw9UPYKBF17/fGpZWHETYRrvYtx2w4KVJJG1uzwOQDWN8P6kmuv" +
            "+DV8o+PIkQXdDP3tIeNrD+3acOmzk+ezOtM/ZLveSLfXCcMg8CMx43Iknvj8Q7uGGl/tc544Wt1uULnZNjsbu53uLUHglhRFaumq" +
            "5Msa7amSdGwgu25q40biXpNcruEaviEkpCEbwOGr/5aJfm+3Z+9cXV0T09PTvNVu2du23xgfHpLOHDgye5vn2pJi4Pk9O66vA8Dk" +
            "idlk4LhbUvKmY+PjxH/9vfeePq0YzVjkfXcNN3kYfl/btNetrVWks2fOSrVa1RwdHbZHRkbsdCbR02PGY98sxHKNXK7h6wp79wqW" +
            "Gbp8Tyj75x/Yvnnla/GMkydFZH7l0o3lcjm4fHmWnTlzjvZ6XW1woI+sGxmJhWF4HQgoPP4KgDoAOB1bZwqLA8cBXDHgHnplqT/k" +
            "unC4ZAXEDwAg8AJer7fkmZk5eer4Sb28Wo64Lvd0LeqpquEYOst8M63nNXK5hq8b5DbMxQKHb+IeYwDeMXKZmhKGiWrCc/htlc7q" +
            "1lqzOfbyqVP2/OxsaDmmFIvFpWg8JUtUqo4V1v3O7OzLUrM97UxNTcnAdoyPk9W9e0XlgUdICAAHjl5+TwC2m8rWyfdtG/rrq8/x" +
            "Q59UK1W2uLgk16utaK3SlBfmVnhUj4eKEnHjsdR3nj4tXtiyhXjXyOUaruGfDkS44TqIsK2oRuOduunp00KZr1z+Ccv0NnOBiBAg" +
            "q6trzoVzF9XFpQU5nkhI+VxERCORgCia9Kra4gLA/iMzH4S4zJ55afrg3beQ6tV7ciHGeODrCqQ3uM89x1erlXpqdalqtOu9qNX1" +
            "1fJqjenGEs8Vi+boWPieStc6COCT18jlGq7hnw7i3p3rj+/de/rUI48Mv2M7+3z18k3zc0sbT506q3LOEYkm1Gq1ypqtJg+CkEBQ" +
            "DWBCCBowqr4xNIPD8cNwu93wCp98/GRD1XVdlmSVMLamSvIxZrJzB49WJ0LIclxNTL98+uUb5hdW86srtRjnTNEjMTkIgU7bgueG" +
            "GoF8mRDj2DW16Bqu4Z8Bjzyy5R1VGWzTTc7NLkQPTT4thSG0QrFo8CBEp22BBxSEUxBQAk5lHlLlNaYTgj394vKi2XRuq9SqGcf1" +
            "BxLxhBJPxGgqFv/UxI6+paePNkctz3lUcJFuei3Rblsbl1dqcrXRIapqIBlJIAwDWJYPQDF4SNcmdpKlb5a1vBZEdw3f2Lsn06Bp" +
            "Ko3Hkwxg0VazEylX69Fu24y6bhADYVFNiUSppCYoofLV6w4+V/6w5fCfrFTr8VdOn0+fPPlK4vLsfKJWb9Gu63x4clJod+9Izsmy" +
            "/Jucc9JutvOm6cqaFiPF0gA2X78F12+5CbFYGt2ug0atDc/FLQee9v5m31ERvya5XMM1vMsh6xLJZHPYsGGjND+/yMqVGms327Td" +
            "7gSGpruMyqpmGEyW5Dd8CzwUQ67rRVZW1+SXpk6SVqul3WyHTGKyahiRmJpZvI2QoWcIIZ/6zMHyh5vNzvtcOyCZdBapVAYbN2yC" +
            "IqnoNDtYXlpCs9lGt2dlUun0h2U/+D0Ah66RyzVcw9cYB44tZQLHG/cRCMo5JbJee++dw1PvxL0ZEWY2l+E3bNkspVJpZXFpldTr" +
            "dZidrtA1LRwdGxUDAwMiGo1KnL9OkicwKZEiQSDkdqtDqrWm2mr1DNsOlcBlsiD6IAC8eIknLry8eEO53NBt00KpWEQ6ncXY+vXg" +
            "foi+/hJWlpYQhiGWl5YQj8eh6+yOa+RyDdfwNca+6WnVXup92DLtEd+3wzAUJBaL4e8PX8J771z/jyYYlQ+/kE4vfErXYjcXC4Px" +
            "62/wdvV6PerajswYZYlkkqXSaS0Wi81QGa95f1TZeEwQsU3T9RxlEqVEioehiIY+jQkhSYwp7clJkWyuej/d6/nXz15ehMxk3Hjj" +
            "euSL+bPxeGTO6plsw/p1D7YbTTAmYW5uAfFEAgODxZIQghBCxDVyuYZreAfwxNHzo9FQMu+4Y33lNQGhRm7oWWbf6sqybVkOOOe0" +
            "WCjpBUUtvBPPnJggAYC9r/7hwJH29/qO+9OO4xEBMF3VoarqSV+hP7XnNmPx6nW7b09cnHxu9dfj0dh/yWfzGdfh8cAV8WajYziO" +
            "bXPhe1TFRpkq/6lRM1GvtZFKxpFJZ8KRgey/2XUbOfjpz3d+bmho+MFarYFyuYylpSVksikMDObfD+DfA/Cukcs1XMM7ABJizKaE" +
            "Ajhw9Vho82i72WLzcwuiZ5oIfS5RQqV4PMa/FmPYsyvxZwee785Txn4SnGyklJ3lcvivHroteiXU/3B1PCC4Ddz7/O5dxfPzK2Vz" +
            "0/VbhhiL6J2OFZ2dXYht2rg57tusT4tiY+ABYcjheT78IIDt2bbLkTvwXPhxz/EnovEoBoeGUa1WsLAwj0IxB9d1PUq/8QPprpHL" +
            "NfyTgTNSkzl/Q+kCQSn1/ECyLFNUKzWl2+2SeDKp9A32s3f6+fsPtTcE3Owzu+27Pdv3qCQ5uqbBULLha2MUdDcXwQYO+jQAnkgm" +
            "eutGx2TXEsbLr5xNrK7WWbXWw6ZQ/UnXRdH3OELO4QcCQcghBBgEtiTi9GdMpsLzOPKFHDRNhmV10e7Uhec5uaeedf8/lSqP7tpF" +
            "7Gvkcg3X8I/EQzs3vfzmY4qi1pKJZFgqDaiNeteoludprVpjjEhbhRD7AOBjAB4l5EtKMgdfuVyA6Rfuv/26VwBg3/HLN8lc2rrn" +
            "1uE/v3rOsbPtzOpy9zertdpgrVaTa5VaKEuq2LRp0/X9svJTR4+K/7ZzJ+ncd1fm165eMz0tVE3TlFJfv95o2tFz5+dYrVpHo27C" +
            "NMU2SgDf5xAACGGQZRVhGC7GZHy804UScv4eTZNvUHUJiUwMxYEcFI2F7W6TNDqRnzCiWgfAL/9D8yaEIIdeOFNAPtKaGB11rpHL" +
            "NXxF2LtXsNyGuZjZowQAZOZfT6ma1Kh8jhlayzR7hILeEAiyqNjF1YkJ4nwj/O62p86lkklRKBTV6ekZvdluS/V6kwdB2Hf4ZGOz" +
            "E7aWdnep+yjwJX8vCfg6KtPXyEcRTAIhbyhAZfe8MdPqJBcWF8yZmct0cW4RES0iJ+NxuVgqfl+P9gQgPgp8wci6YQO8ubrymXQm" +
            "c28u39M0NYrAa6DbcVFebYLnAFWj4CIE5yHCMAQhVHN15IiPvxcIc7GkfIPtykimo07/QMHXdMmq1FcsIyajIOdib00mIPuPLNzA" +
            "qFK9//Zi+dChQ6qn9N9JK/Ykvsw8XCOXbxJ8pd6AzIaF62zX/2CIkPKAw3G4JgLbAMWEaHDCORSARqOG4VBt5a/wuhIC7zZMTk5K" +
            "wIg0MTHqRPU2hadQQ4/JkiRLnAva6/RIuVwzstn0jyqa8vk9E6P7AeDA1OWE1F0wJyYmgtOnTytrXT0lZH9DEIabKFB74uTJyINb" +
            "t5r3j4+8BOClN6hkHFwAHALUdTxerpaJwlSv3mzQbq8XJpXErUIAhAAHn18rMAidEDK3d+/pg5mRsQupRHZ9MplBPN6B6wRYW61B" +
            "USTktTjCwEOn0wWTBFzfHQxsTIcEf8Zk+b95IfcVjewsFFLJRjPvmGYvWFqeN2UJJBY3el/i7aEUix8IudN58sj8Khh/VrHmPj1x" +
            "x+7wn2R9ps5nA8j+nvF17Wvk8nWGfdPT6sEjF246cOxyQRLhyYmdG5euflS7d+8Whw4dIsDuq54M7JueVsNmcLvteorZNYlne1Io" +
            "IMEXoRt6SugHchgKVZIYzaZzUjYjb9z3zMqFh+/urwLvPm8mUdZt80Funzxd/uMcwJcablxVVV2VNcYoo67riXKlQvK5tFos5IoA" +
            "MHW5kWi1m/8i1PufB3B22ZSvJ8zbJgShQgjBCckSP/r+AycvH5ek6ErMWXSbYTHOKbkuKtOLbihDkmRZVmUCQqRexwwRdoNmo+6Z" +
            "3a5pRPUAAJk80RwOHO/jrkDq4FTl5+4fz780ecL+CULpxkKhuKFa7sFxfKwsryEejyCdjsN1fbQ7bVCJw7ZtQigUHvr0gTuUMwB+" +
            "eP/h1ngml/yjQatfXL580Zm5vOBoqozhkcG3LO+5/8haJgh5hkAUQwQbJcGkPbt3f+L1UtVXs9k9feTiVp+HCUEw/cCdb13SYt8z" +
            "0zmzbd9PqN/93P4zF6I5ozqxbbR1jVy+xpLIoTOViNxqkAMHrjMfffRL2wAe3rjR3btXvBQduhiR7A3W5PPnRjzOh0yfZz936BSX" +
            "pAxh9Dx77OiFMiPcFg2M2L47wj3BuB8CBDIFJCFRBk4lDqpywRXP53Kn3Qm5EHcYirpx36GLM0pC+fv7tw0tv7ssfVSCF0ZQtSQn" +
            "VjclNnDRMKK3JZJJJZfNCz1ieIHnSz3LlN0gUZwUQrJPLVAaEimkLDJ5/NJ4GPLrQk4VQugcZcEKD2gJlG+2zODbuO+xJjckVXEN" +
            "SVZGnID+fiCx04qiWJl0tpBIJpmqqZbZ7rjlcpnNzlz2ZU0effww3SyprCQE1hFCToDRMgBMbNPn9u6rOaX+PtRrFhq1LmZm5iBL" +
            "EiSJotHoIOQhZEWCorLAcbwXiay8ZktJa4mXnYQ9199fHKlWV03Pd7xurxWChANTU8vG+Hj/G8peuirvKa5cBudpSuUnDKG+cFUK" +
            "Pny4GvP9HlNV5r5aBOvtEToh4uTJ1elKq9EXaPJbSkyf2//ShuXZyzcura6EsVgskkpm7rT9eHjwmemp++/eePYauXwtxMTT5eiT" +
            "x+buD0NvyGOSdNd7Zl7Eo3j2y13zyJXaH53J2VnNWwzH25Zt+I4VOr5PNE0TsiwxpsjXUyoxAaL5bhiEAWegFDJlAKVUcEEJkyVZ" +
            "8pjvBcz3A9HudZVqtRrEU7HEQF/fjZIu0+lp8SfvpgpnwvJPSMC5iYmrO6L47/sOrXwgn8v9WLHU58uMciEIcxzXD0I+GL649OGq" +
            "MbR3KKz/jSl1vsPnXBVc+IIIKkne+fu23zA/+fJis9vt3Nxpd6Nm14mEAddSqTRNpTIQhOUf3BqrPHa4WssX8oO5fD6IxeNyp9WN" +
            "L62uqZHYZSmRSUvJROJWRWc3QpLOcSH93P3bEvWrY9Y1Y3lwYOjGTtPD6soJXLo4Ax74EPBQqVdBCUUsFgOT6MLI7crERvKF9Rgf" +
            "J/6BY5X/ECbjd6UzqY8QSnzP87gQYoxl+hS8qabu+8f7rcmjtb80vW7wvonR1+ryTh4vr+/1ej/MweGHOAbgU1/JvG/dWjIBXHzz" +
            "8Y9+VNA7HpretLq8NPryyyfZ2QsXRDqREP1Dg9boug2aOqzcfOSImP1KPVvXyOVtIOYsut0wc54L5gEACcnClyWjY7NF2/XTAfeH" +
            "6xcahuNaCd91nAAQjFIhhAAoBAUVjAKUMEpVWRESV1ShhmHIKUBpKATRNUkSgmuBFzDH9aRmvSm13LbDegwdy+qqurLpgj9zG/Dl" +
            "ye7rCRMTo84bDZNE0GB1OR5PaaVin2SZPanbNf1Gs4MBN+RCkNGYM5/ZuXNk9cljMxcEJXcTSVpjwNl7b9m0BACmZfVbppupVZrK" +
            "8tKKapqOOrZuTFLUiByNKt8zebw1FQaMGTrV0qlMkC+UaKdrST3LxPzyEoaro3R03dgvyoHoqrL+g/dtN+qTk0K6qrpSpv99Oq0/" +
            "lM40IEkSLMvE8soyKAvg+CYoIdANFUwm2ES+mOj37MhPf+5QRUSikY+k0imh65rwfV8qr5T/49NTvd+6Zzy6+oY52pldAoB9+6bV" +
            "hx/eeOV+LkBApgmIh39kMa3JyekBWQ7bd965uXvFKC4yIkTCcRy/1+uRRCIBSZJDiTIPgT/ruof8a5LL1wDj4+M+gPOv/r2Gz04t" +
            "G9QO1PfdNfxa2Pj+5xc3dK3eB1rNhlqv1Xqe7ziSLIeaJrNYJBJqkQhUVeOSKhMCskoUaVkFk11BdMYJE1wMBlzcHIQhERyqLCk9" +
            "gDxLKNsaeEGaBzzS7XTUMEToWqZkamqQiEd3TZ4un5jYUui9W+eYyEyLRmORfL7oLy0tBtVKxWcSVdyNgcyI/Pd7xgdWASCtpF6p" +
            "hq1bhaR99v6tpdcifUVAdrab3fjK8ho9deqc1mp1dImpUjZd0hWmxRm0HySgBYnJeiKesIYGh6lp2urKypq0tlZllWrd63ZNrqpq" +
            "SmLYcPD57oxPar+5/2j5+AM7C7/GJIwRAhgRA0ZEA5MJms06LLsGVZegGxoYAyRG+g9MWb/Nff83Hrg9cfELUkdr3HbsH1IVOegr" +
            "9SmSJMMPOO91zR085NJzJ7u/FolGERC44+tIGwCenWoM9WznVx9/bvWk6tH/NbGrcAnApX/sXD/55JlhD+7tXkgqAJ569FHCn/i2" +
            "kycMNZJIZTPR/v5+Xizlw6GBfr9UyPXieubkxMR4cI1c/glhhHjQp+Kuzx2aPg0Cl1Imulb3erPTYp1ezzMdJ0YJJJnClzVNkzTd" +
            "0WN6qMiaRyEO33/rxtm38igdmFr+Serz2yCEJsvy79x/a+mFSSEk5/mVm2Lx2MdjiTj3XIdYtkOkbodEY0ZGZjQO4F1LLopmTBt6" +
            "tF0sllKtZovNzs0pcr3l244v+wHG9h2txR/eme2sulWuSJHwKrHsFYJFn597f7vV3dDtOZFOx1TXyhW5VqkroyNV1u329IgR1zQV" +
            "H5YY/VdCIg/F44nvGhgc4t2OpVQrDbnRaNDqWoUvLi4qkizRvCxBiwjPcfAsBC0AAKF4RWGApjNE4zpicR31ehf1RhOZbALFUhbp" +
            "bBKSRB0Bvl5SSd/rVRAe+l1KSScaTxj9fYPc8wPZNC2xslKm6XT6LsfxdtgLS4FtOuXf+/MXXtJ1BZVKPaFEtLREpGyoicg/dn0f" +
            "e/LcJtPuDi5XK9lGo04jkWjxk4+/dPO3P7jtFUKI+fknTtaG+gcThId+vq8Q9Pf1IZ5ITk/c9dXF1lwjl7ctRs5q3ZhC3/8645sg" +
            "hJqWZXQ7nXHbNIXreyEICWRZCvVIRKQymUCWGGFUCFmWQ0IJZApBuWge3vHXc3vIo+JLLMp+wqQwDEMzlHEGAHC8m2SS/CO6ZpBc" +
            "oSB1O02p3WlI1CayG3hNX5PeNb1wJmeFFq6uXC8C0ROyxtJy5tL4OFl7fLL2uf6+gR8pr1YC3+ei0+3RXqfnea63RzGU5L5907+g" +
            "SZnbQxEMX71X/NjSlnbH+kir1QkFhywxReGhoLbj0J5py13T0pOup4VcUJng/P079Sc+PxkdHhkefsA0beXS5RlyJe9nVT39ymlf" +
            "VRShqkqwZ2d/E8BvX30OY/zDCCk0XUE6G0exPwfP68C2Q8RiOkZG+jE2NopYKrH0wK2xB97cA+m+23IXnj7b+41MIP4EgmbXVsts" +
            "ZWVVXg1ryuCAH8iSTM5dOOsvL8xriXgsn8tm+NiGdWxodPTw++4ufowQIiYnZzVHousYaMwg2pk778x1AWDv3r0MGFCi0Sx/TYV6" +
            "C4fE//nUsR3Lywv62QvnuzMXL6JYKvF777173f5JOSqEOHLo5NyFvmAgnimkFVlSaplI6vLEXZtqX7Xd/hptvF3DizKiheHw40cW" +
            "sgDqQRDC7PY2dFot3qjXnZ7VI67r8mjE8BOJBCJ6JJJMpY4nM9EDQSgEUIPZlYepCO6yLXHsUfLoW3qb9grBdgMXCCFvUMEoHBkC" +
            "HUmWQkPTuGNK3HU8LkkMgRsuT4ymWu+WqaQL86lQYQUiswIFJ8dx/BIAxNXM73GJTiWSif/NGNNcJ1Da7Z7abHbdBBL3RbOFNCfh" +
            "PhGy1yrGBR7/YLtlJi3LCyiVoetRKkuqKjjRLdNTW41eNJ10tHSSa7KiqYQQ8cTR7m8V5OL9rXY3zKSz8qK6RFuNpnfpwqWwmC+4" +
            "faXCfQeOtaf27EhMA8ATz3d+3LJ795ltH91eB5ouoa8vB9/rgkoe+gcLYnTdQDA4VJQNXdn7Rc3VXsU910dXnzpu/qxE5d/vtHpa" +
            "tVzXWu227LuBT5kkTr18Wpq+cC7I5rJibGTYSWXTwcDgQP2qdBtodJxw8W1ChGs9ak9f2fQmpRBDH+CgS0ymVSHE/MGnL97ohqHO" +
            "3cBXVMVTx5QLzz13XnYDR6qUa3RlZVWaW1zgAEOz2RGFYph+7NjF2MM7N7b27t371MaxO9Q3e7Cukcs7JqWcjoZqPNGId6qPbLlS" +
            "dnFivP/8oWNrKZM7j1iW6XfbbdLrWbJp2x7ngYhHE1zNqojHo8yIGaamqnOMkRM7N2Y7X7jv5HnE1zmxnOo8cXRu9MGdI7Nvfnb0" +
            "2FLpSSWMA3iD6+/u7bm1J45V/sp33V9p1Btht9MNCRCqshKq8ruroOA994ysAnjNgLlvn1CffKG9aWkOl1Ij+ooRicipTEYzuyaq" +
            "1SZbWFwj6xSdaTr9GSUXP0Iq7Xsfe67+KOcBemZnl+fxmCLrQSIRCwWomsuU9HqtG/V96I1aW81mbM3PcRLEwQHgwZ2xp558wfze" +
            "TCr926Mjw/lWs4VapSqX16rK0sKyu3HDuj2xaHTT0yft7xYe39Jodx9dWl6jly8toFxpwIhEMTRcRF9/BiG/GYVCylu3bngulYzM" +
            "qLJ88qoH5q3CFe7dHjk+OdX7KBf0f1ZrzcT83ILcrHccVZH8TqfnRmJxLZfP82J/HyLxqEcpf83WcfjxoSN3PrxckayLMxMTE1fa" +
            "mcRujhCrLckhTk7cOewcOHBhrN5tP9Rut0Wn2w0Zk8SgNXhbIVH4tK6bTt/ggM4kqpVK/V4mmwxL/X2yrMjdnNSxr3g5HwnxDnWE" +
            "vEYubwEnIu8kobM940RfFEIcAkCeeH4xYfnOOte27WajEZbLZViW7TFGYBgRFkvGkc/koBnagmJE9k7cnF36Yi/JRADg0t69p5Xs" +
            "ulhaCDH3ZpuLGjLme5C/yOBJiDjwQoW6ns8azQYsyyKyIhFVVYmiRN7VnTMlozoUePQP04Plf5HUCyQajbJMOiNzH6xWbRBZUsNC" +
            "vhhLp0QwMUqcA0fNQ57n/XGv07N6pmmHAULDMJBK5xs8ZG6hUCyurdVU3w0j1WpdLZV6EkAhvOCGq3aQDUXjsU4rIYaHRkm91ka7" +
            "1ZPKa2uxlaVVcvnyvEMk+QbHCz7qeq7XbnfpzMxscPrMWaXeaOLGm27GwPB6ZFJJJBIGVzXpU0ZE//n7xvXL+17q5A68WP8NRtpT" +
            "ex9c+NQjr4tF2Xv6tJLprbvT88KCY/upeq0VX1xcIa16x9Ajum/ocrtUKjmDAwN8cHDQS6ZSFlPkjQdfXP4JQZyn/crF6T07Nk6/" +
            "brOSfKe7QfhC9txAAeC4HLlKpc5m52bCaqVMJUmBqqvZtJEwEtGYzAaGWC6TwaYwlHRDCWNapJKLJY+Mj9/gv+Pr+s1OJKdPn1aW" +
            "g4ysNM+7V3eDQcN/ZtXRX+SpOJ54YeYj7VY3Y3adrBe4cddxHB4KKRaLknQ6yWVJlRRVoZGIwSVFZhJli29FLK/Hq0Woj7+lysDC" +
            "UJP1t0zHD7ngvueTZqNFCbiSThXUeCIOSZbkd6+UKCRXaxqST+ZZLGM6FpKGbsiDfYOE+4StlcsKRQWmZbMgRAgAQcDOWz2HLS+X" +
            "o5QRPZ6IuYlEQlYl/bQkKVYqnb8lkchIvZ6trK5WyOBAG0EowDl+9+Dz4vn7byfleh0qo5Qmk2nk832IRRfBwdji6lqcvfiSPju3" +
            "wDO59LeDcLvZarlBEJBEMuINDZekdetHpaGRoqQqEtcUuado7Kye01YAQEXwHjDyImkn9j4ykQwA4MiC0J2y/++DXvBd9VZ7Y6dt" +
            "0pnLC+h1HVCiQpYNkkqk1aHh/sjIWF+nr78gl4p5I5GMVhRV+owQAeOheA9iPIHXpX0E2vpvdbv2DqfnCFVXck88t7C/W23dYZlW" +
            "xLE9blluyJjPHdOxHRFslCU5p2uCGYbWE1wsUpmWI9S9+E6oQNfI5S1QNo2dXLRv9IzBlcnJyc9NTEwEW66oQt7B44s3Waa9vlap" +
            "kuWVNT30A59JjCRTyaBU7JcTiQRhFFOEMo1RMgTQhKBC7N0r2KtBdF8xdu8YWP7Yl+jhLYGmbcci7XaHGYbGYtEYTcRTikTI172X" +
            "6MiRBd1lYSIMGWv1PENldLPvOOe7wXJGddU7maR9PuxYiVzcmK0o2uW+0sDtnY5FZy/PCc9xYfVMoijaDc+/Ii51Wna22+1Ja6tr" +
            "YSwRJ8ViSYlG4x0jFv1PUrP9i+lUNpJOZ9FuzaFWbaDRaMEybeSz6YLrej8B4OdbABhlJBqNIZ3OIBpPgEkyqrU6aTQbiqYpoWao" +
            "PmXgnHNeLBasXbt2kS0338iy2XRgaMbHqEJzlIjvEOAf7lVbuw5ONY5xji2U4LeuxsccmLKGWovdj+h67Jdcy8Pqag0Xzk1j9vIS" +
            "HDuAoUURMRLIZYvYfN110k23XG8Yhvo5VZMPRpToqXtuMxanphqJSlC5kZNg/eSJE6fv3batdfC5mbtty7m12WqxdrMTRjRjOOq4" +
            "398xe9TxQs6vNDCAEMTyA58S4AYQXme69GLI+MLDOzd2vuYS6Tc7udgeOyVxf5bJhE9MTARHp2vxdrM75rrBSLvW2tbpdWTP9wNd" +
            "k205qjNdj+rJVEpOJeOmEYmeAsIaBfUCEXAIIbGe8vhXSyxX1R+8KWHos1PLhuRI/7nWbI+3290r6pOqQo8YVNPUSxLRJ79+PUOz" +
            "WlDBtmq7t6Pd7hRq1Vaq2WrrnuNqqqbrRiQRyeXyRj5fYIqkfbjcJp9UVK2UTmdELBKTPM8XdsshlXJDard6v+c5ys+BgpimrbZa" +
            "bV9WlZAxmSmyarim+/OKog5nMlkM9A9ibbWC1dUy6vU6lpeXEYvGoWtMAoCJbaT16f3NfX4QfK9pmVBVDcViCRw+ZAm+pqmupiue" +
            "YWhcM/Swr78Ubtg4KvUVC64a0c48sD32h/tPdP8tD0SSMICCcUH4PomIzyhEWjn0kr3HcdzbG9X699bqzWKr2RGtZod0uxasnotY" +
            "LIHrrrseju0g8AIoioZ0JicnIonf3DiY/p+vj7geH0+3D7xw+TAo3RgE6j2feeZMb6myuqu6UpeWFldFda2m6oYhZdNpZsRiUiQS" +
            "8a7bsBF9hWIAAqm/v0+WJPFpeZDN/lOWbPimJ5dXA+CaADB5ulxsVjrf3e50hjudbmjZdhB4nlA0CYVSXxCLGjxiJJZUVTqnUOPE" +
            "xHhh7cDJpY2h722WdO2vdt+QN7/auqgHTlY2SjfnZiYI+aJgJY3LtzbbrQcXl5aCZqPtKIpMY7EIVRTFLRT7/9dNw6T59TavQgjy" +
            "5PMzt3qLYqfvh2OrK7XEzOU59dLlGe3ypRm53enQVDJrFPuK6k03bSWSpPBkMnWdQekvyZISTSZSNBaJkzDgcqvdQXmtiaWFNRSL" +
            "hUFVU9Dr2uh0LSmZEkJw/hKT6Gc81/soBRWpZArDw8OYnr4I3w9Qq9UxMzODVDKFQjHbeeWyKHABcWm63Gu1WqjX61AUBUPDw4gm" +
            "NMSjuhuJKF3d0HkqmQxzhVwYS8SWYob+96pCno7HomcBgIdiMAj9mESkpqzoH1OT8hk9hFqvWffz0PtYt9crzM3N0cszc2JxYRkr" +
            "y2UkEhkMDYyiv28AsXgCtmXh8qXL4MJDxIhSSVbPbdxI3ANTjYQhyarl8lBSeKhmkqcDZ3WuV21/S6vZvv7ixcvapQvz0uzFy3Rp" +
            "bolFozFSKBXl6667no6Pb7VymeykL2yHMhIY0Xhvzz1jF8iXqYlzjVy+Rnh6qlJqd82HVmcrd/XMrmxalsUDn8qqJJKpJNMNg0UM" +
            "HboRWclI7Hdfr6Me/rv+Sw8+uLi469bCP6qimBwGLHp8RQHwGrlMTQm5GXZGrV7vvZVqjS4uLENmJMhl8ijmi5oqqdUlF1938S1T" +
            "U1Py/iNzH3RM+oFKtZ5ZXanoK0sr0YWFlcjqalWtVEzZ7LnU7FXcnmm1FUW1GJPYwOBg2Ffs57oWharKfiQaQTyelDodB72ug9Wl" +
            "ChhVkUzFYdkeej0TQRAS33dObSzJv/7KjPO9jCIRj0XiQT6nRCMGGDhv1qq4eP680GQJinTzz14Kwv/X9QPRbLSjiwvL8Fwf+VwG" +
            "6ew6GBEWRCOaLavUpIw0E4mony/mLxezhZ+6ZeMXWroCgMTYYSHCuwmkDcIn728s9P6q3aornXaLdtod0my0vG6vQ3u9tgsmWDIT" +
            "0/K5DAaGi+gvDiKTzqFSqaBarqPTaUNwBTxkowBAPGVdu8c/7flW3fbaC/bshbl2p7bSbnao2enKzUYvEvo8p6lRkUpnecSI+LFY" +
            "gseTMRKJx/kHP3DD5zjn/6zvwTc9uTx1vLXdtO2faTbaidmZGbdrmp5haFoiEbdy2TyNJaOfoyI8LzGdRqOx+viW5Bs+5kcfJfzR" +
            "R2Hv2zetagV6p+PzF7+cPnv48LnY1XyON9hatvede/OxJpol7ga/Z7a76srCsrk8v4Ch4UE+MjTcS2WSJzRVHZDNlo5Xext/Ofzd" +
            "5GRS1XX+8M6dHeBKmQe55fT7NW35auDV701NyRu728VVe8FXi25QKIgA7+91vO2XLqyWpo6fkNZWK5JtuYxzjoiRhaZydHt1v1pt" +
            "0XPnLirtlklu2Wo78UgSqmJAYmxGj+jDfX2DhutSuE6A5eUyYrE4IhENru3AMk04jglwgb4++GdmxSxktkOW1RelViceMbTNjJCw" +
            "XqtSs9tlIuREU/RIMpmOtNpdtDsmWq0WKAVGR0cwNJR7RtXZWUmiDpWwLgicqKKzJVmiv/FmYgGA+7dF/m5qThy1mrjPcf2/aDUt" +
            "nDp9gc9enjYX5hZC07SUvoGi2ddftDdfX/LSqSxSqQzLpLKSzNSjiqSuOk7kvUYkqna7DtptB45HPv7E4fCDIFT2vM5gvd7JL6zM" +
            "xi7NnFFWV+f1Wq3m8SDw1w9vihaL/bF8tsQgEEYjRieRjFm5fA7RWEw7fz5U/7mTWb9pyeXAs2tjDsTuRrX5HbVaI9dsNHi35/S4" +
            "ANO0iJ9IJOWIEatGEpGn307OTj4fYS3udPWC/GULL/v+2tt2+YVd975Kra4tL6+i0+kRVZH9TCajxKLRz73/vuG/fPJwdVO1tfy2" +
            "iKCgqq5rF15T2WjNixCZZvWS2bhKTqmZGb77Q9vF3r172Yc+9CHxVmL09LRQgYtY9jw55jjuq3lXbwAPFNXuOSO1Sqd/ab6hXzq3" +
            "DLPnIBqNI5WOoFjKQZIpFhZnUa2u6Z1GjzrWXFAqFFzLtHgyEVAo8rOqrmcLff3pTjdAr9PByuISkvE4VFVGr9ND4PngQQBBQAgh" +
            "/hPPNX+FMnZHUtZ+Z5UEP1oo5n5mcGyIVNaqSrdrkmqjhcuzC4hGW/BcDyAEqqognU5ibN0oSn3pX753h/zEFUNsIyFC7QEB7+Ke" +
            "2/InAWDyRHMkDJT/CsGOcMEl23X3zEzXR1uNDrV7DlbLVSwsrNJarR1zHB+UyYhF4yj1lXhpoM8rlUp2xIhGVVn9WHyb/N/GCfH3" +
            "fr58JplJXl9vmmg2bSzM1WKRmHIPoRytZg3tdkNdXasNVysd0mk7cuCLhqbpYSqbkUdGRw1DizJdU21DU1VdU0I1otmyzF7esAHB" +
            "P/c39g1FLp+dmjJkZBPdmV79H+o57HP+g5129/0L88vy7MycLMmyKBWzyOWzcjwZX4xE9RXGaNFuOT/92JG5v3vPrpGX3loFEHKX" +
            "zUXGt/W3ALxw5cW8PKTS0L77lo1ftNtNTEx8SYPa9LRQ58prPwwgIjPVbDTaD1ycvhRcuniJ5PM5f9vWbcHg0ADTY+oaANx3Z+7C" +
            "252bXbt2vUFtY4wSEobu7vGtnS+4yB8JhRAkOXzdLQePn6kAWHi9DeXgkbmtM2vnt3IENpMks8siqwDeorcQlVotq39xoayvLtfR" +
            "6/qIGClsWL8Z6zYUsW59v08Zr168nJUvTk+Hc3MzVq1WtbqdtmdbphpyvxdyiRm6LuXzfahVbVRWq6g3atBUHQBHq9GGAAWjshC+" +
            "uBIcd0fqKQBP7Ttaiydi0dSGDaM1yqh++dJld25uKSo4kcqVVdi2jUw2i3w+h2KhgIHBEqJR6SQPpdMHn1+7KSTkeyjBb923I/+3" +
            "VyW6UQx9Lw/JnSLEgwLkETcgWFqsYWFuCcsLy1icX0IogFgyimKxHzduuRG5fB7ZQsqIxdRFzVBahqr2M8qrgruXxoniAwBTyScK" +
            "fYVfqFS6KFfbWF6twXbbcL0eCEIoMoOiE6lYGh4eXb9OjkXk2Uw66WUyuXYqmrygSiphwBxhdIHJfIURqXbfXaVzXw89kb4hyGXv" +
            "6dNKzok+EALDnPNMdEj5YwBfFGuy7+h0PCZFkpZL1zdb7Q1rK2W7UqmqrVabpVIJnkpl5L6+fhqLRB6f2JH4033PLv8gD8L7mcQe" +
            "wpvKJl5FzTsTYwbNCiHaVxeUB13mqeqWg8fP16M+ndv5Nt1+s421PhCxybO9vo7TUSqVmrS6suK0Wg2MjAyF69atqyXT8b+79/bs" +
            "wX/snMVEx+8JY+3N0snHPvYxcueD3+5KEpTXH/9bgCYgbvUCuplQxaGcOIHAZ9/q3pYZyPV6KzE3t4RGow3GZGQyaQwND+Kmmzej" +
            "vy/++3pE/GU0wX5HlgTzPNO13VZZVmiCMMEA7ssSPclkeUcikSpFjDh8T6Be62BxcQWCAK5vIgwECJEJYdJ1U1MiMT5+JZtYh3y9" +
            "F5UeKPWXevFkwosnIohE9V6t1tQs05YVlcvpjM77BhLu8HA+yGQy/1HTlMfv2EoqTxwtf0AEwa089NMA5o8cWdA7vvxvbM/9dt+z" +
            "VccWxLZ9NJpdLC6sYGFuEeWVMirlKuKJGPoH8hhbN4YbbrwByUT0r2SJ/Vk0Jl2yA9P2nXCEgH9nyPnP7HuuMR4E9sFez77Xtk34" +
            "gY/llTJq1To8vwcBD9GojlQqgmIyi8HBEiuWUpFiIZWKxaOfZ4z97p7x9MLX83f5riSXfdPTqtxh2tUanzEnusXzw1upJPtEhJ/Q" +
            "7eW1N0oXy0YzCD/s+f5wpdeJ2pZbWF6qaGurZVuSVOmmm7do6XSKJZMpQin1vcC7+cBUY2gGM3++zh/4PNNU96MfFfRDH4K0Zcsb" +
            "+808tGtLA0Dj9cce3Ll1dvLEbNMX7gOmSkLg1eTDV/H552aGVULvTCm1va9XKx7cWZo98FzlCdtqfdepU6edldU1hYAYGzeu80dG" +
            "B4Wiy7917+3ZYwefXdsT8OD8Q/cMLH61c7jziu3li0jv0Ucf5XtvuOHsmTNn3rDzPUJIODl5+q+FkbqfEqpQAtsI/PNvdW/T5Y+U" +
            "q634pctz8EOG0XXr0NdfRDIdg26ooDJZjq4zXy562ZcgbrhN0xV/cCTXHR3dqGXyaV02pM9M7Ir+4Sc+V9kqhBh3XQ9UUiFJGurN" +
            "Hhx/AbICKBqBbbuQJP32dhA+c+AF+9v23KbPBIJ8EBAJXVfaskzm128cSWZzyZ5pmr7j2IGiyiSRSNTjcaMaiVENUmfpjq25CgAo" +
            "UfxZaMkzMjXWJo/XP9xyvN2u7W2p1VuR5aU1Y221KrXbFjodGwQyZCZj/fr1uOXmm9E3WEQyHemksrF6NCJFdUPtKRrO7txErlYK" +
            "XDvwYlNzbGdPo97+zlqz+YPLi6vapekyFudraDVteJ6PgcESxsaGkc2mkUxqyBfTSOfj0FSuRCPqc6qV+YV3Q4H2dyW5JD0t4hKk" +
            "AVwpIOwHI0EgYhLCFx68fd30FxlGAz7h+d72TqcbdDod0qi3nWqloXd7PWdoYETesGHshVgstio4fwAEMhfh7SQMz/7ojvE/AFAG" +
            "gP3HLt1X8ZQAwNNvZ4wT20ZbB184Z3MurhNCnHu9hMAoGeUQWxtObhKvK/pz8Eit37PNwXqr6c/MzdLVtRV+/eYb7Os2XycXCrkz" +
            "750YeGFydlaz57wPUkrOA/hNAPj8s/MpVQpukDR6+qutd/oGIrmSX/IannjuUp5QJLiS9uJq6pldW8hrZHrypIhYVlvdtSvZEEKQ" +
            "p47huxq1xr9cXWuQ5ZUKspk+DA4No9SXRyKdgKrqAKi6a2jIPnjE/C9DSuRnovHYPQPNIkslM1IynZx+z13ZnwUACp61bRuBx6Hr" +
            "ccTiKbQ7TTSadSRSEeQLKXBB4Xg+qMRuEgH/LwC+TzBRZmDngfAMUyK/llGV63O5uOK6fsDBfcYgNEUs5dTBhbJTGQzh3Lv3yMLz" +
            "j+wasr2AG4RJL/es9gd93/tIr2tz03Kja5Va4uKlGWN+bkltNbtwnRB9pUGMjIxi/dgINq1fh2hS/yXDkD6VNZSLZd8bDnz3pwIv" +
            "fN8TR6sX/bB7mQc00+10vq3Z6tKlxTVldmYhuri0KpdX2mjWTPR6DiRJQia9CTfecAP6B/qQziiQFbwYEO9PNI20JRK+MHH7u6Pz" +
            "w7uSXE45lW4JJefpU0uDtutHJEG7guAk1/ynXn/e6dNCabjl67qWeWulWnXrtQZs29E9N1QSybifL5Z4MV9A1NDm0wr9311OUoII" +
            "SoDnAO/gm2wUaULCF9/uGJ95aSXnhb085yJy4MVL7/u9qanHfvRVKSUM6MtUFvMP3Dn8GrFMHl4Zr1TXvn92dja2srJGGGMYGx3x" +
            "xkZHWV9/aU1R1U8SQsSRI4LYYsEnRLwWxasxxxAc14cWLx44cu7Cnl2bT71jUuK+fapg7F/6LtkhHGfIDFfpY882XtF06WcnxuO1" +
            "qm3/KAQdFUL8mzNnIAke/lfKlBIPOWSZQVEZFE1CJKIjmYxBiyhgKsYA4P5dkeUnD7f+ezqTuEHRWZ+uRRRV0f7iyaO9+x97pvVv" +
            "y6udPY16C5RSlPr6oWkq5mYvYnm5CcJDaKoK3dBgGCoPQ/5fk5L8UQB44LbErwH4tdf9jC9Xte3yq384+HLlFq/n/D+9XjtXb7Si" +
            "q6sVtBrddKvTjbmOr0MQpb+/n4yOqFBVA6VSP4qFIrKZHBKJGJIx9hc7tpKrm9uZA8e6J13P/tlOt7Vaqa5Ua9Ua6/ZMtdsxm4FH" +
            "44JLcl+pnwyWRmBbIRYX1tBudRGPx6GoMqIxDZLKDzx0h/peQjT/3fadvivJ5UfHx/3JyfMJV8jfQwSinKl//sCtfQfefF7dXttq" +
            "++73drsdp1wu80qlAkoUqshK0D8wYOTy+bMRTT/PZPnpnTuyncnJ5sd270523myH2HtkQadh2FXzrPwF8pjOuZrB91w/UH9LT0+7" +
            "1ER8zhQBz4GKHaNBPgLgb4A3Bu4dPlyNdYjzkY5tjS8szPIXXjxmOrarrlu3no2NjZHhoaFyNqL/yh13XCmO5LoQjMKh9Avu4lAw" +
            "nxJuhkJInIvkW9qlJk9HE96yePDBB83Xx6O8lbfn9VCzN41YjneD2fUHzK6ZdxzPyOUymwkSzz190n7W7Xk/DYK1xx6D/PDDxN3/" +
            "nN10XbMkywS6IUFWACECyApFPB6BJAOMse86eNg6f/+dxi/fd2fy8uPPVX8snojcE3LtYDEWX5yvNZ9uNa2dtVobltmDrFL0ZXMo" +
            "lhKwrSpqVQJdlxCL60hnkxDCe+r+Hexn3paX8MXV3QTiYREiFIT3FFnd7/uiHQr/erfjPtBotArlak1dXlqJLCwsq7VaQ6/XmpKq" +
            "qv7mzddj/fqNrFjs07K5XIuCHGCELSqyFpMV9sO2HQy/Mi+q7XYbQSgNWz1nZ7vT7q6sLvpnz54mp0+94pqWExAwWsj398ZGr08P" +
            "D43J/aU+EKLg+IuncPnyPGKxKMLQBxBCCF4mhPjvxu/0XWvQnZjYVN9/fO5TDFxmndIXFR2enBVad+nyRL1W9+uNOizLIoqsEsOI" +
            "knQ6TbPpVDOTSv7h7u3ZcweOlr9n//NL103cnnqDgfL3pqbkQRpP6u3LTezeffB2IJw8MZt0bZO6pqdHFK03eWI2aUd8++GNV2JF" +
            "9p4+rSR62o3V6JlTAD4V8yJ9EuV5IcTo/qNz380FWePEPfbwzo2d/S9VNrQt+8er5UpxZWG5V6mUeSwaRSad40NDg2ygvyT0qP74" +
            "VWK58ruJO3lk4fdCsPjBZ+auZ2Fz5dD+v6jd+97vesbyfEOW2Fu2Qf3Q7htM4AZ8QQW70F93yMRnp5Y/9f43Ja49PVUpefDlPbf2" +
            "L0AoNwufbDe7TubypfnM0soque66jcq69WMbsnrfZzzq/nsO0jl2DP4Tz9d2gLt2EJrVILTSnt9jnS5FtRpBPh8DYYNQFBkQgQgJ" +
            "/5EnjrTqlIWv7NmReR7A+UMvmLcuN7o/Uy03t83OLqPTsaFoMvpSSaQzWVBC4LpjUA0PyXQcAyMDor8/R6JR9ZWr7mNJNmNwgiDU" +
            "uRAenDf33vHD7kuqlMwL0B/3nDDXbtnf2euZotVsxur1Om93umG32xZhyKHrEQwMGMFAf78Xi8fp4OAgLxX7WSqZRiIZP3TvuPLI" +
            "1fs+dUz8Hyf0f3XmUl1vtRuNSrVstDtdw3XNqu32LM/37Fw+5xcIUxVZsQuFIWtkZNQe6B+Sk4nkOREQbXCoNNqzLCgKg2n1YJoW" +
            "JEUOJ0+IJAmcW50wrDy0M/ryNXL5GuLxF5YGZTZL79s+du6qF+ix52fT77l9dO7qORna1qumnZ+bX6DNRoOoqoZ4PIZCvkAymdyi" +
            "oWv/Z/f27DkAcH17iFG6c3Jydv/ExKgjhKCHXlocC0J3O+GkWM3lfucRQrwjRxZ0j3nfKijTiKo8b5o9MwR/WArk1uTk5P6JiYlg" +
            "IB5n3Z53X7yjth/ateESgDkAcwePLfRbjvOg74eIGNF7Dr5Ye9q13A/3Wr3E7OU559TLLwtNVcTY+nV8eGDQT2Uy5Vgk8rQyNPjM" +
            "m36+mNg1dGnf5PQAo+S7A1mZ+djHPraXEPJljbtvdk0GtpzllG+LCH4KwMuvutUT7aDzrY7p/xCokTn0gv8fPM/fyUP3xm6nzqan" +
            "F8iJE1MIfT8cGRn6IZP5n9uzK/lXAPDYVKVEfPH/CBKUCXFd1+sOdnv1gmn1FEo5CqUUQu5BkhgIodQP7UTg+f+BwDv/zEud77/7" +
            "lnjVC7ybu6b1HUvLq8q589OglOK6zZswMJhHIp0SssRCWb9e9I8knWg84uUKOSRS8Z6mKf8LADjs77Xs8LrAdxvcCQMtaqxNTU39" +
            "UVceKYSgo6FwX3poW6lzal4cXC0Hv+D5zqZKuYPl5Qqmpy9gbn4WQeCDIHAHh4vN66/fZPX3l7xINPp8JKK3ZVmFImm6LCu7wyC4" +
            "+8kX3Y/cO658Ym0NxkwFfrPVM5aXloqXZ6all0+fdNfW1pxkKuqncwl3oK/P27jhNp6Ixz0jGo8YWnzFiMRfiKiRM4qEA6YZvidf" +
            "zP5qs9WCZbnodJqo16OIJfrvCH3+pwL4VkaCw/ufr/zAA7fnL14jl68RKAsLIPABzAMAkZQIcfHDT07N//G924dmnnh+8cGL55dv" +
            "r1QqrNloCNd1kE6nUCgU5Ewm20nHjN+/57YveFokgjIhonro0J96APDYidWMAv7thBACQc7ihhtCAHBvH/T9Y+dPK1QMg6NAiNLP" +
            "EISC80q1ulsAgFKpBISkZ3VNa3/BVS4U9FaZLKkdKoQmQjFq9cytlWqVLC8te2uVKhOCi1gs4g31D5DSQN9yJKb94cR4/5csMZjW" +
            "052WW31aCHx1XfEkGqFETkicNCYnhdYL137y/Nz0A+2OdVOz1o0TwhQ9Gvu/hmGoEtMpDxT0Oi6q1QaarQ5zbFsPXW/33r3i+COP" +
            "kJBwTyJEdCmTKlRGv6QImdBAoVQpSDKFJFEQcDBGEIbBf2cSnReg38kFSVl273v3PbvcXF5Z+vblhXJjba2hECLkRDKGdDYWZgsx" +
            "aIbysizRP+0j2Z+Pp6SOputeJKpzWZa6IOFdB4+vPejz4DaBsAuJJgnAKWWmow1rbg//yXO997lusPKX+xa0w89dzPe6QX+91oNl" +
            "2uh0O/B9GbFYHowBukHVkZFicnBohJVKOR5PRp65/5bUH12duv0vdB9zHe8ux3F/988+2ftp07aY79qjzWZHaTarrVqzximjIpVO" +
            "i2w2gWJfng0ND7KRkRElEUuoqqpXFcX49d1boydeu+dz1o25XBqtVgZLi2uoVKuIxXSMrhtYD8GHIIL/j4jwZUnWmtckl6/poGVB" +
            "uPRaaDPlNONzPw2f3fvcSzXbMs33LSzOY61cDS3LhqbpyOXyLJfJnjNi2t+/Sixk8oWFG1pyuMQj3p+/Z8MGH8Z3Z/c//F33EN8p" +
            "EQqbEDGd153J+8mVLOdXkwqPTwrxcvji5X/BeSATSf7sA+Pr2pOnT0cPvHB588z2sZc+BPxfQoh44uRqhPrBrdxc3cNk9id5afgz" +
            "brSX6pjdX2pWK9kL56bpufNnha6pvH9ggI+NDCGdTa/lCtk/2HF94otsOVNTU7Lr9qdsxRqpOSsX33fPTUe+pG1hairhB4G4Gu7/" +
            "ZkRZZM4X/E/vubuwePBwd6JRbv3wmdMXkjMzS+mF+VXqeiEyubxeKvZjw/qNiMVjkGUVqqIDILAd23I969syY8EnAVzuzPWv5NYv" +
            "fzJF8XyD4vsjEX1IM3QvqifDvr4Sy2TS0DQDAfeP7LlD/SkAePoF6++8kP+gadkfaLVa/OyZ8+qZM+csTYt2hobGEoPDA7zQl10y" +
            "ItoBKmOdEP73axF5WlITS1QigSRBC7gb81z3w0RwX1HltqJpNcrxDBjq99/c/5IQQnnsaOPOTtvJVSv1oXq9Sxbm1jB9YRaW5SCT" +
            "ySGfz2NkdBSFQhqRqApFI46ms9OJeNTSIzINhfjXB15q+HtuSV9pbM+Fb9lWuLpSMcqr5Zvn5mf8S5emmzwUPJ1Juplswt+27Rbk" +
            "cjkaj+uMqWw5lYh3I1HjZVlSymlIR8e3Rt+wKcgqPSFAX+rr67tlba2Cer2CWMyAH/igVP3re2+N/WfgSqvZg8eaP8Xyyf89Mfr1" +
            "7TV6V5LLxC2ll66K+UIIcvCFZY8R0uIc17WdXrzeqPHllRVhmiZ0XSe5XI6mUykpktY/dbU74d69ggZ0fqRgs5Vd20ZdAHji6PRW" +
            "wcl6wsKeYPKT990y9pZd5iYICQ6+NP0K8Vniqk5v93pUZmqf8tz58+Rq7pArtkOIBwnFWdV1l7tSY1Oz3u5rN5uJ+flFqV5vsDAI" +
            "vXgiITasX0f7SkUvEot97q2IBQC6QbwgqLUDfpiMqfrqVaPwW6pBLBZVuRN9cyzL4cPnYr1QSt55Z24RwMoTT5f/davVuG9pYZld" +
            "vDgTW16u0kajh8AX8DyCwGNIxLPgnIBzAk3TEQYBavVakEypPCMldgK4/GqZiYNHTrfSXDSSgvOACFAQEIBCCIIw5AiDIPP4c733" +
            "icDdXK6vlTqdVtIyrbBWq4bVSoU6ttlLplKsfyDv9g8WopGofviB22I/dvBk58e44B9VVPar77mt+BsAMPlybYADv8g5HwLhniBE" +
            "h5ATAlLJc4KRTz678KN/vu9irNt2Rhv1jlGtNdCsd1Fea6FrdsEFRySqoVDKYGSsH4NX4lRAGTmUH8Z3bkmSxpMn2v/O8b3v437w" +
            "b/7vU4u7Xcv1Z2Zm1tWqbVqrN1iz3ghrlapnmiZURfUiUYMXSwWsWzfGhgYGuaxKiiST2YKS+vU3x0i94Z0a185PT4td077295FY" +
            "5D7fd2FZPbRbTega1k8e6xUndkTXFNXgjhd+n6j01gD81TVyeYdxlVgeOzJ//2PPzd6hKsonaFT/fa9t/kSj0Vi3srpGq7UGMYwI" +
            "GVu3Pizli2E0FmfCl9/75LHV52jeufwq63/+Czv95aHA9/oEIW0m0cX7bxn5ImKZnJyU1OS6QpfIrfu3lt7w/69KCJ95g/oGvlaK" +
            "Dn58yxbSe+zo8l1ms/HRpcUVdv78eSwtLSu5XC64bcetYnCg1Mok449FWeLZPXcN1PfuFSzRf3kz9Qm5/56xs+RVySkQ8npKxKWQ" +
            "8A67ddPql5sjJvttO6K/Qa2aPDo9YIXaHsLCEwAWnzvZzdfLrQ+UV6ob5ueWsyvLVVVRdOzcuQWSZKBaa8PzfdTrLfR6FmzHQzyR" +
            "hOcFmLk8H9F0Oa+o6nWvGYOEIE++UP5/Ldu7o9nu5bumm3HsLqVkBZlMEablIc2VTYIHn6s1WvbMzPmlpaX5FcvumkEQIBqN+bfc" +
            "elOvWOrvDfQVEI9HopIi2QdOWN8ZiPAnOYRHCe49siB+d9cQsSduzi4dPNP8jEGlzUKQb4OgCc8X9ztO8K96XVtaXalgba2OleU1" +
            "1Gp1yLKKVDKFwZF+bLhuFMlkDNlMsp3OJDxd17isBTHfN5lEpDvXFsnvPHtJ/KrTtbZxP+hvNrvm2mr5gfLKmpibmUe5Uu1FIlE3" +
            "nU6T0XUj/tZtN4pEMunH49FqPBF1YvGoI8vMgQiUwCPjVdrYCOD01JQw6l7tPggRIbIqE0G5BPLkxI7o2saNxP3sU81f0bXw1khE" +
            "1sLQVVaWl6Cq2MFoYjeAT5jckZhQm5TKU9fUoq8hRBBsCIToZz6XH7i1//Lex05Z5fKa0mq0GOegiXhCyWazx3JD2T+HiWjAxY6Q" +
            "iO8VVWXlagDaq18FYcdnSyGFRwkCWVfecuGCWCxChHN9KGonAZj/IAmG3Kz3WrnPPruc7rbse1eXV3Dp0oy0uLSqdjo9jK1bTzZf" +
            "t1n09eX++923ZF8jq9zwXM71+PtCRsXjz8zXcLWYdcADM/CX3z9x3T/Y7mFiy5YvSrYMCDMIoRz0ikrZ7nRFu93TVlbLerXWNCzL" +
            "wWAmjy1brodhpDB9cRZr5So63R68uoMw5MiksghDHwvzS9FoTPNKpfzuAyeb21I3J08/82Kj2O721pXLtYhjBylJUlQeXImibbd7" +
            "qNcbYIzCD2zUG6vh3Nxsb2llzgK4o2ma3z9YlDZsXMcLhRLVde2Tikr/T0DInwgufl8I4RACixOxrFQQ7JsWqup76wPPGfX9UAlC" +
            "nrAte9g0XbXXsVGvd7C8tIqlxVW0Ox1YpoVsLoNoLIKBwRL6+goY6C9ClsR/SKe0ve125wY/5H/Cw0B3PV/hrnhPq9m5x7c9xTJt" +
            "o1Kt6AtzC87y4pK1tLQoOq0OHxgccGOxCEZHRsjI6IiUSidfjijsB2xhmH5QF5rO1js2/3UARhCEwwBOd4N6GhTv4wHSVIQGFRSg" +
            "ahnAGgCoKi/rmurHYlFVcIFqpYpIRKPJROzbAHxCg+YHgsS4H/y7Q887v+65LoiukphQ13buJJ1r5PIOQTbw15KvHnzg9sGL+56b" +
            "3dZqt7KLi4uexBRct3EjSn0lORGLha9mNfcAfObA1PIJhOThvXv3stciUQkR9wLH9p4+fcJo8siDt13XFELQQ3NzClwluntTX50Q" +
            "IvaMj7cBHHi747vv9sHyp5+a+5NGvZ4tr9X01ZU1apqWMTI8qqTSaWl0eMiOJhKfv3t79g1S0MSO0bUnn5v5G4+H0YfuHn4tlWHP" +
            "XesO/2Pma8+OddMAXotgZqF+T6u1Mrq6Uo4LTkipVMLQ8AD6B4rQtAgEEVB1DefPTaPRaCKbTSGTyaFSXcLS0oyia2pibGxsOJ6K" +
            "/wFeFAd6XTOcm1vqn59digMsMTo8RijRYBhRCBHixImXoGkyJAWQ5bCl60r7us2bTMNQzWQ8FqZyGZHNpnVdVyEx2gkE/VbB+Y6Q" +
            "wxYEhFKKiK79r/Ebif/UafsXHcf5cbNnxyzblcvlqlheWiO1ahOW5cH3AsiyjnQ6i4GBoStBfKk4Mpkkkuk4oobMKfNsytjg9jF0" +
            "nnwFDwkeBK7vtU3LzdWbHa1SrsVatSbazRY834ciy3IulwtLhYKvqEqQLxTkQi7nxxMJYkQMiRDS8ztGY8+rofmTU50FWQr/Uwi6" +
            "ejUP6NU2rT/6pdaIU3mjpkWixUJJaTTaqFbqiMVjrNu201fUp3jtyef9n+U8+LTrhR8khHG4vt+jwcUnn2v/MdPVo7tv0S5eI5d/" +
            "JF61d7T3P7+4wTTtB5qNZthqtVAq9mN0dETK5DIvSiF7/I3X9C8cmFp4rlTaEX+zzeLVNiIeABx84VwKKt1MA9s4dGj6KeDtp7A/" +
            "cXI1whzc9ulDc4lmvRG5OH1JWV2tMMt21IgRVUdH1unrN6yrxOLGT917a/x5vEX+6n13jM1/pfOx75mXcoxR8uAdWytv53zb8UZ7" +
            "HbvUqLdBiIRSqYjhkSFoBvtcOhH7G0nV/tr1Qpw/N41ez0RfqYR8roR6vYbKWhOGrusry9WiEYlqRtT8iOPY1tzsYri6Vo6pmqGs" +
            "35CGIhtQVRWtVguLS3MIApvHkno7m43XR8f6u4PDxU4mk3Zi8XhTkeU4I9I0hXQh5MphTvA/wxAxIYQHRhQhKDod/1s+/0Ln7lbb" +
            "+nazZ6cb9Sba7S6Wl9fIpYuXUK024HsciqJieHgYhUIe/QN96OsvIBozoKoUjFEIeFSIEJyQ6z53rPVvufC+w3X9ZK/Xk9utnrG8" +
            "XJZnLs2iVqmh2+5C0zRsWLdO7isNqH19+SCXz2m6rv0BhPTnqsGi3Oe/Q7joxmJXiog/+VxjmAdBsh7NnMhFQCdPl6NAHu1WjSSS" +
            "2SsJro65K/DDvOCQw5CDh3yrY7qPQFAaj8dJo9FGpVKDqqgYKPWt+9TjjZ+QJQrH8QaE4LJt2klCAEpFlzKxnjLyMeI47c8eXPlM" +
            "6LkvgoiQqTQgRIQykYhghDHGfQkSKJFWfKo2uO9sZ+B+VJKPt9t++OCDJfObmlwef2FpUNAgeM/4yOrjRxbSPbP7kXqtXvJ838tk" +
            "cigWCrIR0U88sGPgf/3tmTPS5NHaAGzXmZi44trdMz506h/e5a+vH3zllYtckhL37t79FdXEVVwn1ux5379WrsWXF1fkpeVlzkOI" +
            "wf4BUSj1yQMD/Xo8kvjNe28zjryT89KTnF6CGsW3UyBcCEE+va+S4FxQyhgUWUUsFkUkogqJkc97tPOS63FYdg+ECGiaBllWAcjg" +
            "IUPgUdQqHZw/Oyu3Wp2srDKfi8Bp1us2CNP6SqVgaGhUikUToJSg021jZTnH/cCqGjG1kkpF6oVCuptIJpZ0Xc3IspKQJeUiaed+" +
            "+7Xi1sftFSqRqB/6ZhByxXH8qON4v9zpmFheWsHaahme54NSBt8PkEikkUxkYBg6orEYSsUSCqUSDF1BJCJBlkMQKgSl3KdUuuj7" +
            "WG/Z7ofMnv2hxYV5lMs1YZkWcRwXfhBCVSMYHopClmTEYlGMjowinYjoiWQs0A3t4IO3x3/utaDEF7p/AyG2dbtgAHzB6PcJwh9K" +
            "dutVt81FyDnCcFkIHvrN1Tl4vq/4Xjjs+yIVhtwIPJ9Zjs0t06GmafNu18Ta6hqWl5ZgWxZSqfSoENJvqboGQoFOqwnP8yRCOCeU" +
            "ByAiJAScUUQIFR/kYbCH88AUInQoQUBlmRJCFZlRV5IlzpjkS0zisqQUJFmWLD3WUyIqPfB8688UWXrmnvHoaza9yWO9ohy3zTs3" +
            "57rf0OSy/6XFDdTjPyE4Ow7gzwkV4512p39+YcGRJIZSqUTyhYKnG/HPEUL4/qNrt3jc+09Uo+bBo6tPNaLFv3jky1jtX4/7b7qp" +
            "jFcTF98unn2llXKt7uZ6bQ0Xzp5zy5UaOp0OMukcHRkdMUZGxl6SFPkviKPvf6fn5kO33+49fvyckxg6NvT0qVPB3Vu2LH2puh5z" +
            "c1ApFfcIIRxVVTVVUaHpilAV2Vc1Cs/xh7rdLnq9LiSZIR6LQ5JU+B5HGFJQKqPbsjF9fgaLy8uEyUJRVVmJGLqey6askdGhcN3Y" +
            "8N9SQv6SSdJoHzL3bdgwMADqS4SGpwThL2o6eyovDc91yOrmgOPHOaed+ydIMDklsoKEP8CFeISDg3Ohuo4vtdtdzMzMY35uEctL" +
            "qyiv1aBqOnK5DLLZDAb6B5DNpVAo5JHJpiBLcp0xnCQs3MW5H3L4NjjlQhAQKtU8j6+v15pYWlrBxQsXMTMzR1zXA0BQKBQwPDyC" +
            "/lIRA339yObSEKH3KYXR/y3JzElQ/cxTL1p3+IG/gVDs5GHgQYiaL9ceeOxI426fe9t4EArP97O+78MLfARBIDzb8T3fFY7tyV3T" +
            "ChzbM4PAb7uuH7F6lmpZjiEEJWEoUKtVUK1WYJomDD2CWr2BePxKZrnvO/BclzMmWpQKE0TYQgQOBw+JQOD5XmA7Jvc8VxBCmCQz" +
            "KkkyGGOKpmrCiMQSqqIaqmLosVhMSqdFfywap4rCf811/U8/8Vzjb7W4Nht4oKHvPRR0aGT/8dpjD7waePoNSS5xzy53oXfBrhQy" +
            "ck0XtVqDr6wsI5fLo1AoCD1iyPCD64QQ8587vvKKxuXfAOebQEDinXb0s1PLTh9W/X8or+YrlqiOLKyvVSo/0mjWizOXZ6S5+XkI" +
            "AVEo5MPBweEgl8u2hwcK/+HmjWTpa+RFCwGsnj59Wjnb6TBCiJgUQpq4cvwNJDMyAveVafJkNGrcHI9HCedQfd/jjmd5vu9bhm48" +
            "oGoK4vEYRkdHkExYMHsO5ucWEAYc68Y2wvdNBMIHDwRU7YrkUywW5P6BAssXslYik9h7/7i2DwBOnhR/2vDaewUkWTDuSAp7cveN" +
            "r72ox/cfK+8Fkz5y8AWrz7WtHwBV1jVaDTTbDbQ7LanV6aDd7qHXs2GZHgw9gaGhOBLxOPLFDPKFPAqFLIyIAl1nPBbXQBnmUgPq" +
            "B9sr5u8GIUl6rjfS69qi2+sp7ba1s9XsqfV6E61mF5blIJnKQFU1RCIG8rkcSsUrxBKPGReNiPap3TdrP3voGEpBaP1QxW39N9/3" +
            "RlzX7rmu7bue6/tBgCAI7hdhEIY87HGBgBICAkIJpTKl8AkgBCFCVmQREXqoyoovIGwehtyKRUPfC2WAeTwEYZRJYSCI4ASUMkAA" +
            "qXQKpVIBtt2D65iOrDBPVhAKcDsMA5eHoRSGPOQ8RBB6EueBCEMRQAjCIQQFkwkhMiWyKiA0z/WNpt/ROy1LJoTKnudLlOEj6VT6" +
            "XyaSscVoNCI0XY0wRj0I8ci+p8szlLELssSeLUSTh7+ce/1dRy47d27sHDi2cJj4VwpTu64dNpt1rK6uIRqNQdcNJlEGTvHBJ48t" +
            "Oe/fOTiJK2USnr4Sy7L8gBaI99Zp6iCAz72TY/OFp1WqlfzZ02fJ/PwiXV5eUUqlItatX082rNukRaPxvV8rYnk9Xu27dEX9een8" +
            "zZ+dmjr3/vFx683u/MeerF6OxSJWKp1krXaXd3sddLo9ww/E/UTSaMQAikWgWOhHp+3i2NEpXJi+iFwuiy03boXr9bC8MgdBPOQK" +
            "KRSKWQyPDPKBgUKYSiefa3iVJ64+r+Y1fwoQNUG4IgKe8oV/G4DXdsF4Kv98u9H+DhHg46bJ0WqWUamXMbswg+XVJZSrVdi2g0w6" +
            "j3y+hNGxARQKBeRyGSQTuqOo0nnBw780ImyC83CH75guU5R8a1V8RGLyL0uSmnPtxm+0O2Z+dmbemD5/ia2tVuHYIRjVMDw8ig2b" +
            "hlEs5pDLJ6DrCiKGAUlWn9dU9svpKKaePObcHYbhX7ium3Vcu9Pptrtmr9Vttxu9drtl96wetW2H+L4XMiYJWZKZrhskEo2phqYj" +
            "EokII2KQaNTwJYkFEMKhVDYlmUmUMD8Mgk7ARY9AToY+KRSLJTmVzKLTMRF4IdKpNEaG+iqFfOpnPJ4YokTsZkw8RhkucsH9MPRA" +
            "QPpA6HZCBHdd97kwFB1Vle8QoUhygcEwFIrjuKpluYbZtSOm5cbbrU60UW9prWYzbNQbwnU9qW+gn4yOjqT6+opBqa/k66rqcS6o" +
            "oHyLpLBQVaTvX/abn5icFD/3pWouvyttLs1I56m+FlOffmFpcK3VylNG/UgkimQyRWPRxKKiqgoh2CwE2QzgDT19qI/zocI3KZL8" +
            "jrjtJk80k7G85Y3391vcEcK2LFFvNYTneYjGYjyXy5NSsSSn0olzfbHcHwBX+gjf835rm2Jb03fe+ZXpsV8pNDdyduL2695yd1GY" +
            "7CiKHOiGRqq1BtbWqiwSi2F0LNghODuvKhHoOofnCoShBd8P4Ac+YvEoRtcNgxIfmXwEoB7iCT3MZpNWsS/vZTKptqpKr7z/1px9" +
            "5IjQLVZ/iDCySDsv/3JgbBgjBBHKmHfo+NrtjudGXYePL85d3tZqunc0aw46bRe9Xg89s4Nmt4XAE4hGIleklEIRfX396O/rQ19/" +
            "CflCEiLgf3rvVvqvCSH8yZNWxXODCdfzZNezVd7jv2GZpmWZlmh3e0ar2Vbr9Q4NAgJdMxCNKDD0GIrFHLLZDOLxODTVABFAt+PB" +
            "8zq3hNz9xGU/4L7PjZAHPAx8Kwz90PPswPVN7nl+CAKuyAohIAHXVUiyTFSmIBKJMMOIMt0w1IgRhR7RoCkqkWTJI0QIRiWhaIrL" +
            "GC1DiGzICSGQEzygAQgNA1+wlaUyFheW0OuZYEzBus25v9syRBpCCPpWdY6FEPTVDeTq/336qRerPyoEaYchV3w3vNnsOXpPs3XD" +
            "dDWZaSqBRAFGXU/AD9pot2xcuriAZqMrr67UZVWRDc4BSWHQoxqSiSgr5rPfkUnjd/BqGs43BLk8smWL99mp5bgR8p+UGZNSqZS3" +
            "fv16aWhoiOma/FhOHTzX4Kv/hhDyRfEqe+7qXwDwW+/UWCa2pVqvLaosBECCMORhMhkXA/GYNzI0picS8RXZoL+0ZQvxDhxrZ8Kg" +
            "/nHHCrf6DEcPnxM/f+dm8o4QzFu8VNj1ul7FXyxp8SKTWajKamj2emJudh6yJOOmLdtGkaMlAgBCQnltFYsLa7BtG+l0EqVSDv0D" +
            "BcQSijcWljqE+aGioSbL9JysK89RhT8uU1J/7IXqJgu1nxFAthOY3/PtV9rlTgPAuaqILc0v/bRpO0Oteq9YrTSz83P19OJ8Bc2G" +
            "CcuyoRsycqUchoZGUerLoNhXgqbKUBQp0A21ruvscuhbC0TiH3vmnLL14EvdRwM/uDHkQvAQkW7bkhrNhphfmNcWF5bh2B4Ailgs" +
            "gcHSKDJbUkgk4zAMA2HAEQQCva6JdrNzhUi9AN1eR201y6rr2GBMgkSFp6jUURTZU3XJMnTViUQNP51NBoqscCZTrjBFMIn2FEVl" +
            "EpUNJsmW4Pwok1VXZoxJCtsOIiQhhAyIVUkiJyhjf+O5TkqStW2c8xEiaGDo6i+k04l4da1KKpUq2u0uttx4Y768jAPPvCD+PSHk" +
            "6QNTlxMkUG4JJVgPbB94kRDCX7/+p08LZa23up6LsMBy9s/dOzLiHnq+vU5Ka98SjSX2uC6/pVgScc/x0DM91GoNrK2WMTe7gIW5" +
            "eVy6MAsehqCMAowhGosgm8tgaLg/ot8aM+Kx1HcB+Pg3lCuaufZNPc/njmM6ET0iDw6oIpFKVPSQTo+PE3/vXvEbY2Og/5RjUoWi" +
            "6briF3IZKJpKCvmSWiiUlIhmfOYL/aP991GIbVwEJiBBYnjHmsgfOnkyHnhq/vWxLF8OFKKm66odS0S6uqZKhAjWbDYxNzOrei5X" +
            "uWDo2S4Wl1axVq5BViQMjw5iYKiETC6ObFbtSHLikWQfXmQU5LosXEKu6OB/MjmrDcYT/xEiFBCYMgwurhjkKxvsXnP8xAsvj7Q7" +
            "7b5atR3tdKxIp20nK2um0mx24LkhGKOIxaIolQoYGRvFxk1jiMa0Y4yJQYHwaVkNf2pIjzRHR4nz1InGey3X+X7f9Ycs02Nmz+U9" +
            "05GuBO41yeLCGpaWyghDAUOPQJWioESBKhtQFQ2aqsLmNsIwgOuE8H0fvufD9zlcy4Xv+gh5CFmWIcvwJImaskS6uqZ2IhGtG43o" +
            "vUjMcHRdZ4ZmEFXT/laJ4imJZYnEmgTNFK7W9wWu1PDRtBztknYOVNRet0G1AMwCwNGjtXioyz+QSsavNyKGHAQhPNdCvdaA7+OW" +
            "MHB+DMDTEksTX3T3kPCLKyQefGn2PcvWwlZJ0y4QH0/uHhnxXjXwXwLwG0KI/3HoBeRDwf9IYvThRt2BH1C02w4IkeE6ISwzAOcB" +
            "PN+F7XqQZBmNRheuG2Cwf5Dks5l/t/+Z2soDd2f/5F1PLnv3ChYbmn1f6PnbO92ua/Z6kBUFUS1CdVWhEqE6AOdVV+xr7thPHz4X" +
            "U5mWec/OkXl8DSqjP/PSSs72/Hty+Vyg6TohlNUj0WhF1/XL1KAHAeDAsaUMBL8HMvm4xNRKHDi7c+M7F1VZtTNuXLSzk5OzCxMT" +
            "/3DbThmdv4tEIoVCPjMxOjo43mjUo7VGQ5l8+iCTqC5rkRiIpMC2QlCiYGRkFOvWDaLUl4URkSEgsqZt/441G/49I/4fb85lzhy8" +
            "YPaLrtsTHFuFwM6UoT8yfn109dlT9u4njtW/tV6uDi8vLyXmFubNhbm5sF5rxGXZiGh6XNfUFEbGhpGKp5HJppHOxpBIRWFEI4Gm" +
            "0SMK5/82pPzfc+7d6Tv4l6PXk19/+qQ9ykXww55lb6zWGlJlraEtLq4atWobvh8i5AQQQLEwAIkxSJIEAYGlpQWsLM+BSQSqIgXJ" +
            "VEIk4ilJ16PEMFTQqAJwCrkvBVkZdBgVMxCiTMAXJJkZiiyVqCRalMGUFdqVJeoxKi3KjJ6499bcFwVa/snkrDYkG/333Vm4/DpV" +
            "uP2lbYvZzpPPdr+TxqVfyOay3x6Px2GZLizTQqVSRjypulcl58mXF397900Dy1c9g8++Mp+yvfB+z/E3A0RSJXpq962DF/cKwfYf" +
            "LX83BNtCiJp+csp64v4dkf/7xGF/2DZ9VKo1XL40g9nZOXTaXcQSCQwMDiCTSaPdaePy5Vk0Wi20Wh1IyytYWlpCX18mlctGfnjy" +
            "+ebkxO2puXc1ueRyIAEhfZ4QVHCfgIBrmhJGolGuyEraFdLo64Pj9u4VDACibGlUMLZh8tDc2gTwjmaTCgiy3128T0BsjMVi51KR" +
            "1GeliN6+66bkG4L0BJHvgQjjsqw983p16p1CtHWa6+mx1XL1xbflBXuVgH7z4LOtM0Mjfb/V7rR6/jmLnD13wTB7Ti6WzCpGNAFN" +
            "jSOdLqBYzGDDxlGksxogwkt+6KdB6SYughEwOfn4C/WPETv8M0Lky6HgY4GHvooTfOJTByv7l5eq32KZ1vWrq8ut2blZc2lpobe6" +
            "ttTpdnpyMpUWmhZxk6moGOwbxODACIqFTCUSU74NkjBlRfHv3kLOAsBTU93HwTERBPjBzx9u0mbT/E7bdAfq9XqsXK6ypaUVOjuz" +
            "SCprdUiKCsMwkM1mkEmmoOkKmATYTg/1esPpWN1OGIRQNTmUFe4nkjpRVJUYUdlWZUliVEtHowaNJWI/WchE9t28Dm1CiLu8LIzp" +
            "tXYfh+X7IedSwDlXhdhzy9Dql3L95wwjKUB/cfLo4n+c2Dn4toz6990VO/PKvPihuRllRy6X76+KOnpmD6ury1C0/C0HphqJPePp" +
            "9sTNX7jfRz/6UWr74V1BEN7kh35ICLoXeHsOAHLHV1JWgA8xoJ/SUIOgDzzxnPefLdPaUK20sLq8hvLaGtqtFhRVRipTQn9fCUPD" +
            "Q6hVagjCEGSRod1pQwgOP/DhOLYbctnnlEbe9ZLLxAQJjk7X/iqskW9JJDOFaDzUKCGGLDEuBDlRjPedfsOiDi/fGAgyfP/Owc8A" +
            "eAW40tj9W7b32e9Ub5fPTa3oiodNoeAOA8vs3lmcJ4SIfc+s5KJR4K5tpTohhBMuQoB3Qs/5wMEXV3q+4KckgdrhfX/QfPTRR//R" +
            "vTcffvhh96pY/Q/hox/9KN2++0fS37K7r37oqHMxnoxNb9w0Oqio1DViutXrOaFuxArReFpNxPPIpIvo6+tDJKZBkrEYcPZj4MEC" +
            "I+T9gshrXNY//dBWYh58yXRFgI84dkBt26OdTm+s1erevbq6jNWVpdB2LFWWqJdM5hr5QlHSNNlNpVI8lciIaDxD06k88tkiwsD7" +
            "g/tuU74oyJAwOYcgUC3THfPc8FeXF9cwN7uMtXIZjXoTzUYb3a4J1w0Qi+kgoK864TkkiUAzGE8k0maxFFulLFiRZFXVFJXGYhE/" +
            "FotaiirZTKY2AVUpWFZWBKNyb6nc65qElFwA6O8n1quqxdvGi/vylbu+tf5LMV4uT07Oart3j7hv5/2jXZi6rtlDg4MQnKDb62Ju" +
            "fhbxFMvl+owbALxhju58+HvW84DfhJAwVVYDStnlH9l+ffijADjUWyg8Q1DycqhIP8s88bMhD//12toaLk7PYm21BoBgaKgfmUwG" +
            "pVIJ+UIOyWQcyUQUoQhRKObR7nagqRTrN4whX8wJwyCHqXX+wjeEzWXnxmwHwF8JIeih4ytpz/feJ3iwGVScfLPf3QkDKjHptqkp" +
            "sW98/EotUilQpXeyaVQioAWHBjHuhpTLlB18ubrhwLGF8SDwd1oe2IFjq0eFEH8N4LMHj61ACP6g4FyloXhAMFrb9W0/9nE8+qj5" +
            "Ts7R889fLiwKufPIlzDofsu3fIw17dX3Pv7M/P733DMyd+DZxk/omvI90bhxTyITs3qO1ZMkzTUiyZFCdkAu5PuhqkDowwt9vPeB" +
            "XeRqlPOvHzrubPYc68bHj7XGXNPRHYdLlhmo7aaJxcUyFhYWsbq6jEplmamazMbWDSt9hSIbHMyHpb58OxqNtBiV/ysRkkUpoxAu" +
            "VRLqwdfFD6VB1UHfFROdZntH4LFIs2Gq5bUGLl6cw/lzl1CtNGD2PHAeQpYZNEOHruqIRaKIGCpUlQjdIJ1YTKkmU9F2MhmtJZJG" +
            "RZKVT0kSnRNCCCbJXJKE8DxvlFCM8TC0GPGJ4HQLCWnuiaPLdWj05INbS5WvdD0efZRwPIqzAHDg+cU7Jl9a6AI4/g9eeAMQXYyI" +
            "/r4irJ6FucVZmFYLQ8M5zXMK9xydrp1+9XvAwanLd3HQ7dznEpMppcBn99w2euKqnccM/LsF5Q6VxB8+NB5d/exT1Ui12hZLS0tk" +
            "YWEOnbaF4aEBDA0PYsOGTYgY2mOKJv+BLEmU9KV/S9Gl0sBgDqZlgVGOoaGSnYjHf7ydivzNI1tKwTeMQfd1XpHaY1Nnn5CEEQMJ" +
            "Lr3Oc0Kef34xZTLcAQHmRGra5OQsCyLqjRDm9Y8fWfjcQ7uGGu/EOMoLzy7EB3b+rqYqHwqFyLm97o9LVCKM0DVCWIQQcftTJ5Ze" +
            "ue+WwZcBfObg85ePMqpfx6VwMGD86IM399vv9Nz4fptHi9u+pDT0KtH+2Re8aOmFI6dbv01YoijrNOX6HmVMDqikG1E9oslK+Ayh" +
            "rEFIeOn+26VTAHDkhOi3fPeHLNv5CdM0pU63i3arFbaaJhp1E62WCR5SUDCUSn0oFHKIxw0MDvchm0vosbgmRSK6pCqKKivyzfdt" +
            "T/zsm8c5PS3il2tLP9Ntt7bUa5308lJ1dG2loXXaHnodD52OA6sHGFoGqYSGaExDOhNFMmUgGlORSseRSscgqYGra3SNyWJZU5WW" +
            "prOqppM1SQ7iqu5evnPzG/p3n369m3dyclKamJgIhBDk7W5KQgh65swX97kCAK5LLzani29PNT8DqJps5/JZVCt1ONMOOr0GavUm" +
            "sU3nvYyRdftfXPmUIIEahOHtEIRJTPYg6GHJ6j81tbxsNJfoT5rCG2aUngbYH1Go2f3HGn84P7vy4MsnzwS1Wks2ojqKxVwwPNzv" +
            "9fUX6/GEVI1o8u/ds1P+DAA88Zz98f5osRSJSPADr8IYurGYfiaUnb97ZEv0LUMdCL5B8PhLMzc/v2301KOEcCEEPfjC4ocpJS0u" +
            "+HkBegcCMQYqGKFEASXtAOET7xl/6xatXy2OHFnQO8L/cctyRmVNIZos75OIfjyA81OU08n7bh/c9/U+j0eOLOiuHqqtFhCJR7cT" +
            "wgaIkE/cvz32yheM152c46n3h9z/r4HvFzvtjl2tVUW5UiaVcoVUyq1IpdyinY6JUnEA69dtQLGURyaTQq6Qhq6xVSqJv5Vk8WEh" +
            "/CYEIEkslCj9KJHVFwOfUEpBXNfaDu5ttaz2puWVZWlubjlz6uUL6y9OLxZtS4BChWGkkIr3IZvNoVDIoljKYHAoj3whASNKEfDw" +
            "eYjgU3qEdqgUtgncji/8qEywSVCvTggJKXgdVLiEEZOF5NTE+D9c0uIfwtNTZ0tBwPL37tj4yj9OShZk37Od9xFf/vSFc3P005/9" +
            "NJZWFnHv/Xc6u+68ZTaZirUVlbQo5R0I4RIqUarI/2PPLbkXgSuV6zwe/rYfBAlD1/9gz235//PEC43vajfaP//yy2eMZ58+kgxC" +
            "od02fitu2LKxkc9lPpNMxj4aQbs9/mrh9smpTjYIpR/iIQ8p5zOqgWdCHhNqHuauIfIlN8Z3teTyxBMnI0oycRdT5Zm7tw68VhX9" +
            "948fZ2OskOUheWLPjuE6gJknDy9t4gzfwxE+p3QHH9vzJaIK/zHYtWvIfvLo4kFNoxOEiRWuqS9ObC1UDkxd/i1q0cq7YU67RoM+" +
            "uHXrVWPzk6+5NV/0bpOJHIQcsW6v+6edTq3U7nTUWq0adrtdw7ZMz7Jt4noe0Q2dDgxGQMEwODSGwcFB5HIZpFJx6AZtIMTPT+zA" +
            "nzw5ZRWDAFs8z4/0TFcN/fB3fK+rmKardno9avXastVrLPY6jTOm30OvZ0uE0rBYKoQUGpNlA+lkFoMDoygUCkilEojFdESiKjRd" +
            "QTKlwuf8uXtvZb/25t954OT0NhKwYS64RxjzBQ/XhCdWJnZsrr8T83j39s1rhJDVd0A+F71VsS/XH/xmJKr/UCwWjcuSDNtytUa9" +
            "0ydLiqEocZ0xNgsRLhAaPMXap09c8U62Nwoa/CQLWBESDbkgm/c9W/7e1cXlH7x0aS4or5ZFKpOw4rGE1defl7L5tBNNKAden7R4" +
            "8PnGTX4Y/hoRXvXBXdnv/IpG/m4ml88fPvOtEGSzpEgLD+3Y+NdXj09NCdnEfDajDddvuAEBIYQfObKg+4ZcvGdrafZrMRYhBHns" +
            "sYvKww9vdF93jB0/Drp9O4JDAAuOL+wUPo+nd44c2A7gzBmQNXtxa5L4F4Cx18LzNe1N63IDoFz84rXyNkBcaRR7Bo5zgwCOo7t9" +
            "u8ChN0S/YPfu3a8FVh145uxGwehg0KaHr471yan5dYEbPOgHQUhlpksSrXMJrzBIihB6nAjlBhGw3YxoN/NQWJ1ub8vc/Cxm5udw" +
            "6eJFWLYJPaKGUUN3Y/E4Uoms2lccYJlM1pGY8llV16uxWERWFNYSEv0fe25BeW4O8oJtprwuftA0zX/XbHS0Rt00atU2VtdqWFtd" +
            "Q7W6gmZlsRuG5nQsE+lmsvlYqdAfy+f7klEjntK0qJTOpEk0YnwmakTWNF2tECa9xH3n1/wg7DMihqAauYdSbwRhcLdDer/8vh2j" +
            "a293TZ99ZT7lcJbbs3XgIl6Xm3X48LmYx+j1IROc81ZNUdXmxLZtra/2vTk0N6e+GoPCp4SQcfw43irv7Y/+bHryueendp8+ew4j" +
            "owMYXT+EjZs2hKW+/CcfvjP+Ha8/d//z7Q1C8L8TQhgyY3uZRJ/omtavdDpt49Qrp+lLx08aqqZJ119/AxkYGOC5XEZKJhKn1Ag+" +
            "fNWTue9oLS4R8sdc+AYV4QyNsF+8/6Zi+anjl7aHJKA+rLmHb7ml+g0puTBGGA8Fp4TmDh650H//rk3LANDgl7/F7Fr9lcYp43Jd" +
            "qf3f/aeWGqG/jfZ8tv/52ROaqr549y191XeIVOgzx6uFJ44ufABxubTvyOwJWaJd1/Min3v67HAYhmLxKcDnHIHn6wEPWeOJxrpL" +
            "ABzLEiEPojOefwuli1QIIRiHL4iUEGBRIrgAKMQrkAAqf9HDp3goEJqECJfRZ6wgDG06/aQpKcSSmBQCQEhBPvXkVPj5Z1+Zsu68" +
            "scMPn10nwqAoxVkGr3YipF2+zHTlXEhwL5GYDoI8FWJDKHiUB/awZZoDZscf63bcbKdlot1uomeZaHY6IJQhFosjkYwglYr72VyG" +
            "Z9O5IJfNS+lU2mOMJAkRhwVxT98/Hpt87Fj5wc8+7f13y7aVXq+HXtftbzd7tFZrae2Gh3rDRKtjwuz14NkuFFlX1agWyRbSfrFY" +
            "wtjYaDg4ONQxNMNRVE2ORo3y0GjmB7YMfaHF7P7DDc48/ARI8LTl+xcUiUzT0Dutqgl7cnJWC2JcBQCpO2ZOfBkJtqANWctmq4I3" +
            "JX2urIRuYURaEdRRuK+ZqSudKL4qfOxjHyO7d+8GGR3lADBOiC+EeMtNXzMUJ5NJIZtOwzRdLM6vIJctsnyudN3h46Lvzu3ktc6S" +
            "FLQTAhUQchuh6gnLM3m92uyfm59zK5V6KMkyS2cy6B/oF4ODfUTT1VMq0X5sYpvempoS8vg48XW76wVx/TkEdglULAc9ywcAEjjL" +
            "UGmcuwr7hpJchBBk/8uXc0oQcDkiXNcxhsLAvwtchA4z/ur94/3Wpw+d+p6VldXRTtuUGKOSoqgsEU9Sw4jImqYTRZUCVVFf2H1L" +
            "ce9b5Wa8XUxdFolmdfUHBA/XuZ4L3/PCUHAhwH3Xdf1Otxl6XkAd2xaccxBCBUTILcuB49ie7Vg8DEMR+pzxgFMeCgYhQkKYAUE1" +
            "QkG4EIy8nlgICAiEEBCUCBcQJhC6XPimHwQOROgIBkumLJAkiRi6TgdHBjE6NFZL5DJlz7LHIWiEKeqFh25fd+CNdoJKiUthhvNg" +
            "KAjCe/0glHo9J1mrtPqWFqpj585c6r80PSPpuhYm0lk5V8jTQiEnMpmEH4mq3Xg82o5EjReiRjSQZJkxgk1cIEogGGXkSVmlJ3vd" +
            "3gPlcjm+srLsr66sykvLlVxlrVGqVlrp0FMpD2WoehTxWAy5bBQDfUm7UEjMxVIRK5lM8HgydjYWix1mVJlRZJlCQnvPbckX9wrB" +
            "ks+tbiNCbPS75id1fUP4VsSx/4WZeyj4Vk64C04vPrBj/ZP/0DpPzs5q9jlfvF4q/efA335m6e8uXVp4/7lzF+nC0hJMu4cdO3fi" +
            "PQ+/F6rGfv++2/Bjr7fvPP50fVDWjV+nVFrsmd1tr7z88s0vHT9uqZrqF0tF3tdXxODgYDOZSn4qIst/duf2yMrBqcotAXc/IEnh" +
            "J+6/ZeTs4XPVmGs1PyQICBPk6YntG962C/7dKLlQRZAHQrDexOYNnwZwZv/x+aYQwb19r54QCE5d3yeWa3LfCYkkK5Lj+lIkZjJF" +
            "UjljTGdM/cAfXFzY+bufOAYAnAgQQvBmpuEEPBCCCgr+heJLAj4j8E5NvSBTiZY450EQhAAPSYjQEz4XXugJx7aZ7brC9xwOTrik" +
            "SADn3O6ZsCyLB5yDCCH7fij7ridREEYY0xgB5eCggsocnIBzhDzkV14cERJChCAICOEuCPc44X4YBtR3XDfkPpGYHPMliRiUyV4o" +
            "JM8LRQia9+1gq+vB4IKnDMbWHzi20keYvMCi6im/5a03PSfnm/541+wQ33Wzpmmr7bYZbTV6sXq5Gbbr9YZn9nhEldxkVE2W8pnY" +
            "utEhP19ItWSV1g1dqyeT6k9c7V5w4Gjtr4Tgo4AIbMvZ0GzZkcpahc3Oz5uL83Pe6uqaUl5raJ2OFbHNMBrRslo8biCbTaJQyGN4" +
            "tA+DQxm5UEjKUUM2jYh+ppTI/cctW8gX1QeOXoQEiAcEeELOs7+feF24/esRirAGLjpgmNE4eVs9gPr9EXFy6Iz4537xFY11svl4" +
            "p9TORheX5mijUaOtVg/VagNDw7kfPHDU/XsAr3UNfeiezOJjz9nLge98X6PR1Ov1ese0TJ5MJfyR4cGwr7/EotHIMw/uTP7K1WsC" +
            "1+sTLBwgHEUAZ+/cnOtOnrjwUiCEjLT6FWX0v+vIhRASPvnSxRkwqFePPbB9eEUI8ddXpRBFVqVMMqMyqkhmpytZniu3W22pXmsw" +
            "Pwjg+75q20HEdbxtIuRMEMoghEQIIUKI4AtCggi44CEICSlEgCsiAyeATYVwmMwCXTMCVVVkSZIEk6inKDLVFEVQSmRKaaDLqq+r" +
            "msQIC2VJ9iWJIpsugHMuS0ySZJmpnFM1CANJkuQIZaxHQExKASEggiAMhQgFISRNKQBGOQRvccF7wP/f3n+G2Xml14HoevfeXzo5" +
            "1alTVShEAkxoMIHN0GSLoBiaVLc0kty0JFuSr5OsuXJ6rj1jy6HFGY/lcRzb1/Yo+Fq2Zq4tULKkVovdJEEWu8kGU4EESTAhFVC5" +
            "6tSpk8/5wt77nR8FkCAbYGo2m2zhfYAHD6pO+MLe63vjWiaBRGIYSgqkwYmKE20Y5BHIFUqlfCdw/MAXSvnOMEpoGCYZZlFixAXP" +
            "ODdIyYEIk1aSJJkwjLC2vhYuLy1Gy8tL4crKCoWDyAv8TCoT5PjSS3dFe6+9JipVykk+nzuVL5W8TDpzyvHpW5L4ciFE1JobhGfL" +
            "t4awoBQlbLHcbLWuPHr0Ne/ksZnk1MmTqK812BijraUon86FE9XicPPkdm/LlktotFpDuVKC6+FkJu/OpwJxnKR9JGD61vmABQDu" +
            "3UXRgw8e/ReFgi9u3rvjghWMe27Y+crBg7Mnb/7s5vdd/t+1i6JPwtp3Xfrt0dHSWBhGm197Pdhk5nQqDPvU63URxxXJ0ua/oyUh" +
            "Sn5ytd4onTxxwsSxzUxMbJZbt0yq6mitkctkXyUlvn7u64O0fEVbrN9+zcRTZ3+275pdLwIfvOL1qcy5aKZIgq+YOrLy3Bny7bdN" +
            "Arsq5efyyAjpwlWuEO2209EDJ4pDCsPIG/TDVKfVTXc6/bQx1n8zQiShznRz6jMhmAWxYbaxYGgQMTMnxJyAjfJTgSgViiqXTSWu" +
            "68PzHCGh2AiC9F12XBV6whk6vgNHKFKO0r7jwnGUcFwfUqnYkP4qGTkQwrlGSZqDJ1+646bayjnJYH4FEPXnlndZq6U2bLL53OLN" +
            "uwvrZ6ag6ZVXENTDU5tAWlsSnzWGSiRkQCyyDBkbbWpxkqgoSgQzcsZwJYxoNI6TnOUkZRI4/V437naaw0Z9bbCyvDRcXV3pNhp1" +
            "Y4ylsdFAZUYytH3b9mj79q1xLpv5w5xf+uc33SQ7zPZtIetZt3zfvn16amrql4HbkDhLV8fD/pbl+cXh3KnT7sryquz1ujabyapC" +
            "vhhXR8aj0dGJ5iWXXBJesmNXplwaget6f3PfLfK/HDoEnDwJ+160nQDwfsOWd5sU/yTbPftqB6an+Zvr6+u/XKpk/pLvK6lN7Ddb" +
            "62h1ishn3LsB/PZGKMe+Xcavtlqd0tL8Mhbml2QmG6TGaxPu2Ngk53LF/9i6KXf/ffT263qm4DHzzorVhzneTyW4uEIaY7Vvk84W" +
            "Zn71nX0ELMTrnh9sEsrxg1QqVcgXnDAyTqxj6EinE23TUZTk49AUmCnDfDb3RIKIGSALZlg2CQADgiHmiNnGAMcSbAlg6UqTSaXa" +
            "vu9HiiQgQMxEUgohpUxLSayk0ILIklShI6QVkk4qEgPHDWZiwSd/5HNbz5aoX5ieXkith7jj0W/Pr339mWNH7r1x17lDjUceOrxU" +
            "pSjeHIXN6tSzs+MPv7g8c/fVY30Avf37+Vhhx+nbCLxZCJlnUgOAKgS5qhx3KITvKsdu8TyejGIeGQ6iXLsXqvVGC2v1Jhprq6q5" +
            "tpZiawpp318bLdcwOTap09mUHh0d43Kp0CwUCsNMxotI2uta8cqffnjq1NN33vYWH/E778O+DYoFPP7teZPynfWRcinW27dla6NV" +
            "ByCqlCuyVK5SsVC22Ux+tVguhsVC9uueq75uuNN5/Nvmqn23jEzjor1pe/dS8jtffXWtMlJanZicKALA7NwcMvkMgi3jlwPAgWfN" +
            "/2LX7E9qFld0+0O0uz2EUYxypUSVkarM5/PGcZzX3wksH7V9KsGl7vRfLcdeShjO/vqhQwp4e7b+ns9uOvDka/VnkjjMJ7G7h3Jp" +
            "4oSkISI25BCEYw37hsmzRnhEG+AizuTZmWCJjWUGW1gwmKUVMUgbtsaSREgkjBLczTu550xmw9/p9zoEADailJB0NYzVQtqEiVoD" +
            "bU+kAezbt+2CJctWbIpW6x81BE8hOHLw4Oy/OfcpK7pxBop/PDEwTDrrJvSHU4dm540WPwa1mGercgRyLIs0gQIWQpOVjzHkGxLk" +
            "QOBvWsk3sY28wSBWa/Um5uYWsLiwjPrKMpprdRQLOZnbusUZq02kxjfVOrXREZnOpP9LIUj9Vtt0WZKftTz8q0Ynd5GkGx9+8vQ/" +
            "uOuWLYvv6mkKteh5XnN0rBakM9mhBBLPTwe10TGVz+WfVI7/kmPTT6dqmeTm3RtVn4e+tfRTknA9gIvg8h25FycaqRb7k5ObklY7" +
            "wvzCAkrlMkarFTz6DP+iMeZvM0t/rb6OTruL4XCIJNHwfB/lcokymVTHEJ74Xh/np5YsipmferfOxzNM5V0A89+HQ1z/oN/7jYOz" +
            "JXalZIofdCC6ZOXRm28ef7NF/ODB2aCd2KFDNGuJIAW10Tv+pMnu+qIl+xmyxDDiKUg6DKE+LyArt19X/GUisg891fz6IEp2NZut" +
            "zNLyimg02qrZbGPQH57hOAmwbds27LpkO3LZlKmWSrZarVB1pNzN5dL/NVMp//bZTQ+gPjW98L/RUNxOknaw5Xunnpo5sO+mbafO" +
            "hkaPPnV0XEZu4yztwx031Va+9sgbj0+Mjf9IPBInAkJ7vu+lguyTm2/b9O9303e2yDObb0P5T1yEku80z1W2VKzwaC1WrfYclpaW" +
            "USwWsWPHlqtHypV/zyA9HA4b/f6gvL7eQBhGUEohk8kik02/4bnqG9VUsHIRXC6c2P2+Z+8Pzs4G/SX7E2xtSjji0B0fcpxg//4j" +
            "rhDRj0ALp3vj9v98rrv66DPHrkxY3NAnnVaO83KcH/7Wvbs2cgtTzy7tZoPNzAjYQpLE83dePzZ94LkWTIIvPPxU98cefKKJ4SCq" +
            "NZqd0dnTc+qN14+6c/OLGIYRiAjjY5OYnJzE+FgNY7UqAt/RSkL6rjPvOe5fueu24mFgo438jptqKwCwb+/EGoD9U8wqeXL2l6JE" +
            "/5mHnjpxWhLCR546LoRwipEnH8A51BZfvPPSA19/4vSSNVqwoY7npmQxGJ3bTXTeHpEv/NCmuYswcoFyqVSHCsXCz1X7mo8dW0B9" +
            "tY6VUhnrjbaoVkKkAudbSTJYDcPwpxqNJpJYw/N8FIpFSKl+9fYbUv/l8efbO6emO6P79uaevAguH9KmpqZUkrt0pwNsiY0hIZRk" +
            "y64U8sUf3jt64n19xgszhX5PEACkMznWhlnJNrVOhY50VV1J0ROST374o3zVEK5aZ8G9d8bBiVSG2JJlNSUonrtn587kwPTSPm2S" +
            "8diYu4lkhoQ6aEDP3HNDdfob0/XLhr3ot9udbqbb6bmdTpfb7bbt9oZ+rzuQSWJQLpUhpYPAD1AdHUWtNobqSBmVcoE9TzFZ+7IA" +
            "/uodn9+YJ9q/nyV4+bP79/OD5yZW9xHphw4efw6W94AQGvAMCXbA8etfuHn7dwyF3nPrllcudAXOR9F50S7wYLWm4/s+5bJZE6Q8" +
            "KKXQ6w0xN7uAfC6Lyc3VUYZRjUYdjUYTUjrI5dPwfReOu1EN1Zr/DxamD+AiuHxYM4Ud15JJ7kssOZaNMIn12cKHwpcPTNePITG/" +
            "e8dNtZcA4MGnj+YcytwspJoktsIa1iAinZjLfJdjwMIkHU0CoU44UU7wB3fdOPld6w/dd999ZurIyjdd3U2d/dkjz57eDqXLd167" +
            "7Tkwv3GWPe+RZ9ply+anjbZZrY3jKGSCdPbAXddkDr90gkdX1vo31FurxVOnZuXJkzPuzMkZHvT7loWUuVwemyYmMTY2hnK5gny+" +
            "AD8I4LkuUqkAriKSEt+CxM/dcVP2Tbf5y1+GffQpW92+vZnBO9jT7rppx8EnX5599ZbPbG59WG/yocNL6UcPLv85IdXTeD80BH/C" +
            "zU8jRKy6qXRgMpkUZ7IpCsMhTp06jXwug2q1lEtiu9hsdrC21sJYrYpCoQjf9wGcbaqlNpi/pyX2TyW4fIVZ/Mo5Dz0i4v3798sv" +
            "f/nLfO6Tb2pqxmdrJzXwBgmuCcNsYLNSkmetWZKSTlphFt58st6ws/v44ziQ+PPbBEmHhDWWXbaWH/WF0THYkcLs1GwlwQYlZyPP" +
            "8E5PSafHNxOZHa7jnV4+eujEW5v0y3bjWFkCDwAAXvnyl/l+IntWz/rAC29MEMur2CZVZrgPHX59rQ3M3geYqSMrGYTxrYmWFWak" +
            "YK1MEkrpdvfv/c7XZwbPPPvK7m63v6teb6i1esNpt/oSEDqTydtUJmWqI1W5ecsWjNVqXCwUUCqPkNF6SJJDZvuiFPZV36H/7Zbr" +
            "sitvD0GBJ5909+/dW+peIDx912a0/QcPBpjPmfvu233e0fy7r64Npp6e/8NhqVa/CB3vbT+0d+vSY891fiPw7WS5XCyMj49Rq9nD" +
            "0sIicukstm3dOgnC5MrSGrrdPibGFfK5PHwvAEAbe15E/1xI+T0Fl09d+//09LTTdrI3ITE+C8VkrdGk2gJ2KyBBSs4gSeB4Qd2S" +
            "00T91fC2224zjx8+ldfxUAapckGQ17x5d+G74nJ58OhR756dO2Mi4unpaSekkZG27Ge8RG0Bc9nAgNgxLDQLIVmClLVsQE6DrNmq" +
            "2TCRMICBcbwn7rlm2ylmFg8dOv4XoG2elIwlCx9SNYylGTLyGmtpQkonq5T6HWNwl471vf1B5K6vNbzFpSXv9deOB7Oz8ykhlPJ9" +
            "D6VSCZVKWVdHqqY8Um6n06l6OpUWvucZx5WJUs5+S/Q7vmBtR4L6vm0bAur7jxxxi81ijYW53MbRiS/s23n8w16no0ePevNr+kaC" +
            "Xdh38+7jF6Hho7EjR9g9tb7+v586Nf9Lr752Ur326gkcf/04Nk1sxu233w7lOjj47eewVm9g7/XX4pprr8Dklipc1/y5u2/O/OeP" +
            "4xg/dZ5LH6kK6zjPihKYGMyUIqBsjHZJOg4n5gZBCBM9SNhSQoWtq998/ujyvusuPSvA9ZGM1J9NqgJAQ024Dve3OQajCRIjGYYk" +
            "YHTsCyNShiCIhGTCYWVNy0phJONaDSqzFUqSrD4yvfDAIy/MewLuZgMusSVjIZQw4jJi+QXLVLUs8kmYWJNEVw76kdvr9wutdtdp" +
            "rq07yyurzupKXXW7Xc7lCpxOZ6haHdFbt24ejo/VuFQpvlgezX45dhADQHQCvO9WCs/nFRaenv95zdF2PUwgJK79o8df+d0v3Xbl" +
            "sQ9znTqdjk1UqpFEzcZFSPjobPduih8+2DpYLhf/wpbJiezKQh1xrFFfWcfMzAL8IEC3MwRYwlEugiCA43ogij42RYxPH7jk1Lrb" +
            "1acFqEIg0o5lSgASYAHLhtky08CyFYKka7TdBSEvPfDCiWySxO0RcdnJs3SXR4+yd/gw9Lt1fzIzff3YMTcdUTXR1kqSRW2HgYAb" +
            "N8LG0ftuvnl499Vj/UenX14W0q1aWGXACtqCoVxD5CpIFxZP3Hn9jmfPfu43jzVmxDD++9awshY1A3O5IjflBer3WYtCGCc/YYxO" +
            "mKQCZMpRTl1APbHSWv2ZubkFOXd6Xs3Ozfn9XphSynWDwBebt2wZXHX1niSfL7q5fDbJZDJJNpuC57tdnUSbmivm32ZF4ZduvPEt" +
            "xYGp6YWKNWJfYJKv3Xzz5uEtz3aKViejYTzsDnq9kJlFLp++86Fvv+q58crrZxvj3mlPPvlaFgBuueVtjG5nqQOOXCjXovrrlbzn" +
            "t667bnvnk1AB/DRZqpj/RqL5hYkJ8fnKyALS6SzCYYJTJ+fgegGiMEEqlYHnBZBSQikCw3Eugsu7eAxTzK+KI8fHrNGjZLgChwys" +
            "cMBkYK1hGBZCGQuQkAitZUcY3iOlM9PtnDoNIGFmevSF0ztym3rL2OhLOS+wHHj++I0e62zIlJPExpDVzIgNYhS8bIwzkqQ/vPcz" +
            "J6eeP7Et4WQrmD2G65IgXwqVEqTmGcJ95PDiF8iC4pD9bj0sQfCIThInjGI1HAwlSZkTwrmPtCTLfGUSawaBlFSOkO6oSUyxsbZa" +
            "PX58JpmbnfMW5pYcbbQtl0udQiGdbNk6Ybdv2yEKhQIHnverlvENJv0zQFK0Vl9q2ebWkvbbxuR1bMYIRkeCygDmbbI+GSXhIAy7" +
            "vXA4gJAwJpGwXnpLfWTk6AWukzjw7ItjCqqDjd6i92Wi05zQiq5cD+O5x0+dOoKPWJXhB91uuZy633yB/zbIfapaHRGVSgVLCw0s" +
            "La1AKQeeF8Av+nBdBSUVdKJ70ueXL4LLu9nzx7eyw9tYQggWVggZsqUuSIMVQZASTLZFQrURAlIwdbr9xo/ve4vQ58xT8tX3+ioJ" +
            "k7LglHRUxFozNsg2HEEkrJCjeEvvmAHAgVM1UoTKVac0254j3V2wblsz/3wSx5PRMJL9Xljq9gapXq+X9PtDd73Zzq6vN70kMb6j" +
            "vOsd5QmdGFhrYS3DbuiJ1QBcFoZ9sDZIpQq4+ppxFArZfnWk0CyVcu1UJlcMApeUhCXC2t2fyxwGcPjgwdmgr5wbhBRLd3823zr3" +
            "/O68efPLAN5ccJYHlX5vfTkcDJMg5SvPC5x0JrWgR9ST9+3a9WZC9uDB2aDVCu299+6KaINa9NgH9Tzu/PwVR6empk5+pzfE9MgT" +
            "R7cBSt95647ZizDyLsnda8WzDz4R/uPxiU1/f8cl22Gtg6X5FQz6Q1TKPhzlQAoJIQR0krQ7+eAQAEwdnt2tdTJ3594d7Yvg8lZC" +
            "N9WhZMJogAhsSQiyun37tVc+C/DZPx9Jkx0R8dQLLxxKjBd4xowzybQQXNIkPGuFVETxucN6Rsp1YjqC0H3apuUEa+P0+vZFbYbj" +
            "RHxFfzD0u52uu97ojrRa3Vyn25OdTk+u1ZtydbWBfn+IJLFgY0BEAHhD/S9JkCQx2FqUKwVs2jSJnZeM48rLL8PkZE1mUs6vWtAz" +
            "JPBzWpufIYEByLzpBZwZIXj8/Zyz1rHuD8LIWqaclxLpdPbFVj557VxgYWZ67LnXNxc2p+sAIrzP6z01M+N3X26IH/3RvW+y7p0v" +
            "zHrw6WNZWHsjUdIEcBFczmOPPjt/KQv6wh17J/6167rPlssFvuSSbdTrJJifXUKv10epxJBSARAbqgjKGyn3wtsAPGwMXa2AAi72" +
            "uZyTc0ml8hzBY9bWgAhsrADyB55/9Q7gNegXgEc0BVOHT6wba9bBUjmubT72u//XwofRBjpDX9gCsPTIs29sF1KNk7VpsFDaysKj" +
            "h2f/8iMvzh6886rNL99x1dbnH3upTsz2H3c7gx393iDTanVLrfVeqd3ucH8wsHEUu2CVYVKklIt8roZ0MIraiEGvP0S/N0S308L6" +
            "egOdTgvDoYY2GsViEZVKGZObJ7B16xZsmhhDtTrCqbQfKR9eJq9P9VteWgh6jsj+mgzDb50FgodfXE5FeoErcZVvumkyfDcgsIkJ" +
            "SVjrOq5Mp/xG55ZdR85t7Nt/5Ij7wAMPmPvuu++ND3ot2wsLTjw+9p4JxXtv3NV5cOrFb5FwzEUYuUAukKI8W//yR56r3+ZKnAh8" +
            "OdyxY3tqdamNwPfRbnYQxxGiOIIxGswMEsJl1lUAKPCm3znpv/I9rRZ/6sBFWOucHTE8K9ZqiQQbpN6MTYi9OIqKpNRO4iRItKTb" +
            "/oc/98r999//+If5zjPUiDtJ6vX60ecfqOy44WoDvgdMeW2QIlJ7Hz5U/29miPkooq+EQ3tVY7UnFldWUosLq9n5+WWnud5EGA1B" +
            "ECgUKigUSxipZlEu1ZBNFeG5aQwHEZrrTSzMLyCO3kC7NYQxEYQg1EYncNnll2Lnrq3Ytm0L8vkMpLCQ0rStjn6qvWb2CSn+e9kt" +
            "7j+bsP7GwdnS48+c+jybpOghNexSL3r81KmvvzO38fTRo7nu6aaDYkWH3XXfcVz2HE84MvXaOzuGc6Ha7o1cfwrnSOW+PUl7OO02" +
            "8+Z8crL5pMBOOT4vwH/9m6+O5Z1M6+yg5r37rpq/CCEXNmPFFZa1kKR+tBTg70Se+le1WvFPjY9XLk2lPYAYcRxhOOzDmATMFsYY" +
            "QBizkWin5Ht9jB87uBx46qVRcvyMUq7diPH5bU9RobQZnpkDVo619kzCgYJsRHpdhTHtYmZjDEiIc0MYNgDgSQljWRiQIwwLIUWH" +
            "yFkULt5gZvrWkeOb4qF1rCt7d199yeo3vv36ZdLlGhI0lPTr+zYInAnn8Kbu27ct+spXvvLK/fffb6eeWakZ0nezxSU60s4wSlKD" +
            "Ya86HMb/ajCMC53OoNRu94MoikUYxYgii1SqCD/IQyrAdRxkMgUEQRauG4CEh14vRjuJ0W51UF9ZxcrqGjrdEAyFbLaAVMbDxOQm" +
            "bNm6BaO1URSKeeTyDqIoPi6s6VoGM3NaCL3t3EUjZY+M8PqW7ZpMOFG+aD2+devbGtkOHpwN2uutnYm0Klye9yzId11fpjw/0b3g" +
            "OyQ2vLJ3at/eC+tQ33XVVYONkO48XuC+3b0LvS8j0mEUTSYXYeN9PmSFOgXQ1YLt1BltpL//2NP8++WRwvTEphoG/RAEwjDso9Vq" +
            "YL25hiBtkc06+uM6xo8dXKzyrpMkL9Um0RvpkbM8pxtFDDIYeC7YWkuCEDNkIiXAUacrlZOEHCkTW2OMJaUkpCukVk4r38scjiLD" +
            "KLR8KTI/ZNlmSEhSrjx022e2vrYRInxFRPHP3gFQXlhen3rx6GNhaPcMY+05grZKoZsA/vDAs8e/YFgu3X3DtsNnvdAb/syfcae+" +
            "/D86gpWjI85ZwyNhZJ319V5hfb09sri8mllZrheWl9dUfXUdQTqLSqWKarWGbVu3oDJSRr6QQTrtw1pCHBFazQHWGl3UlxpYXVzD" +
            "0vISVpeX0esPQAJwPYFCMY/RWgkTmzZhfGIMpXIB0hFNZnuYCdNC2Ydh5I3EtsjQqW9ML1z2hb0TrwPAnTdc0QDwyLvdj3XDvtBJ" +
            "Ya3VcdfrbRGkAnfT2AS5AX377s+NfYcK5L5t7y5w/2FzXbfeuqV5ETI+QDL8+snHDx5pvZRD/k3Adhwgnw+wfdtmxJHFyvIqBv0+" +
            "1hprWF7OIF9Ucb4w8oMLLgKUWKu1kErThueyIXtBRhOzNZY1NiLExIItCWstEzGzRUKR5zgyYd2DIqkg82AZuQk7fTdx4cabVcuZ" +
            "4Yp7RLBWVugTzTW59ODRo94zO3cmAATh+BIL6gmmjI1pjyJkmEBgQcbY/IHpE7dCyh3K2jc31tQLM4W45f2dgYkrOgn9brc/0Vhr" +
            "V7q9fjAYRrn+MMp3e7Fj2SXXzSGXEygUixgbq2GsVkOtNoF8sQDXdQEidDpdrDcGqK+0sby8htWlBlaWVtFqNtFu9yGlQLFQwMhI" +
            "AdVaCePjFWyeHMfYeAWuJ2BtnAlD7AQlJmbzX+7+bPkfTU9PO3FcVa4r3zOOnmJW+4j01NSRTIzhjYMEFYeDxHVjmc4UfOE6r9/9" +
            "uc+sXtzCn2x7Z5e54wC+56BUyqJcyqHTamIYJkiSIQb9rk3icD3RYfyDCy7CtUzmHJ7ajREEIjbgjdCGGQxh9VsBEzORylrAs0N+" +
            "+q4brtoggJ4+kVfXbu+bl47eRDr5EpOQuiD3mG7361+4effvAcAjz5+4nvrupbdMz4gDxOuqO/+Nffv26QMvnRhFIvbZRE+RK0Oy" +
            "jmJFtwjQDQS8dvt12791dlL3sUP1O61O9vb7Ifq9MHt6dqH6yitvVJrNjhsEKSeTzVOhUEF162Y4Oz04ykEul0WxkEaQCjYammJG" +
            "uz1Evd7C7OwCFhaW0Wp20G510e8OMewPwNYgk02jWMhh2/ZJTE7WUB0toTpaxshoGr6Pp5n0FToOfWOsVEIXlYubABw506x2wbDi" +
            "a0+8VHSEew0AmGeOlQ4cfOMpAzEahcnlUcien84lk7lSR0qxwKRfvbh1P+HVokMntzDkF2DphTuu3/zsRmiJNxKtX85mM59Jp10E" +
            "gYKxElIA1saxTobNOBn+4IKLlJITo5kuFJhfyN0Wwkjwi/s2XP0N13DvjvbUFCtZFOmEjU8kYgv7ihfVO1NTU8rmt1zJlj9viX0S" +
            "5AiIzShsfRJAS4fWVY6qCcp07t67qQEAjx0+uR6HdqcU4oo/fuqU/+CTszfEiQna7fZ4u931BsM4SGIura11RodDHRgtoGSAtJ/H" +
            "SKmC8fFxFAolpFIb1HRSEsI4RKvZxXpziPXGAMsrTczP1bG0tIJWq4letw8pBDxHIZPOolDIYWysgl2XbceWreMoFvMollIggfk7" +
            "r8fnDxwa/C9W4ovMZoWEXYO174v0p0CO7pEY48SMx6H1mXEFsxbGoOjKbNH3vLmsov94MTz5lFSLYg7J4WPacU+d/dnu3dT73T9e" +
            "6xWLBYyOVjAMB+j3+6iOllEo5oae7w4dwfYHElz2HzwYWGh3wzmBJiISGx1Y730xrRGG8ZmpIzN63+4N1bwnXjpdDONjn4PlkrCq" +
            "51j+9g999tI5IsIj06e+ZC2utzoxYPaEVJ6RZAInKwDA61+yZEsLX7/jhg1gOXikVepG7ZsNczGObToKk1vW19uZen09OHF8Jn1q" +
            "dq7kOkG2WKykC/my2n3FNchk8vA9H5kgQK6UQSrtt1zPO+o6Muh2os+srXYxv7CME8dPodHswhqJJCEMBhHYEnRiEccxioUsNk2M" +
            "Ynysilqtgk2bKhitFdbLpdy8dAiuC2gdf4vISwD83T94sv6Pg4y1kWbunjwYPfTCzNWITAlktGXNfqHw2r7LJtY2KkFruRt3VTq3" +
            "3HJ59/Hp2Zf6cXRVfxCm+oNhwSScLhRKqUw6Pa189Vu33lS9CCyfErvjph0rAFY29tVssN2d1B0T/VWj1U1CeCDBKBSziOMIlZEc" +
            "lyrZOJtTi27Kaz7x0ktFbbJ5tE4tP/744/GHadH4xIFLPihfam1cBcsIBMXMzO9Qs3u7t8LWGtrQE7JWSBZZik12P3O9+NpCod/t" +
            "3EQktsBQXwaZqR/as8GU9ju/8zuSrdoKNmmGYoJIk6DTMPyoG+a7zEwPAHzFKxMzBw7N/5RmXlnvNfYNBtHW4TB0okgXup1hsV5v" +
            "5uurjfzM6cXUwtyyn8sXXN/L01gtg+3bd6FaHYXnKEgJCGmhjUniJGn3u0PTbPexMLeOk8eX8drrp9Fst+C5HhzHhRASQlgEgQJR" +
            "CuNjZVxyySZMbq6hVqtgy5ZRBD7/pztvTP+tN93gZ3s/+9h07+5916UPENHbWuwffPZoHrB7WBuWUpKJkj6ANQDoNbs/8fWDxz3W" +
            "UjRb/WK73at1u1EhiXVOSDeXh5NWfuZv3HVT7tjFLfvptIwInRbqvwDh/ywR/3E2623O5bd8ZnS0gjAcIJV2V/y0+n8Ljp+5Y29l" +
            "4ZvPHpuMTedy66S9L33pSyd/IMDFBWABkLAxQ0q8F+UDCQ1hBFgoRynBFo5m+/nCoePXWGNTzNYzhoxUVEni8M3CdHHrzXsSnVwB" +
            "ZiOFlEy0v4hNT+797EaZ9sD0wo9XBc130vnFaMhfHA563FhfR32l4a43Wpm1Rjvb7w6LjpMqOcrNbN2yw92160qRyxVQLlVQzJeQ" +
            "z+fgOArSxRDWyPVmz11vdkZarf6dKysNrDeb6PUS9Lsa6UwGjuvCWA1rDbSOQYKwecsYRkcrGBstY6xWRL6QQjrtgikMLWTtwecX" +
            "R7TlvidTu2yS/Blrdf6hZ3uVR5+dn9GufJFMnA8X6q17rt/5xOOHT71ok3DUkrxMrvObOROhVLfd7P3QqZOnndXVNb/T6fmO8rJb" +
            "tu7Iba7VRrO5/HFHiCYzi6mnmrcmOtF33Vo9eHGI8NNj9964q/Pos/Nfh0D2h2/O/a9TRziDvvkp18edrpe60/Hkr915U/q/n319" +
            "LNodR6ZXBw6t7t2z53tW/v9YwcUYI4SQxAAINuENmdILAow1hkAAEQlr2BFEBBbKWD1ijTFxnFjASF+kXEF6O4ClM6B0mzHWISLp" +
            "Cqcn++K5vfs2gOXRQ4tb4kTfEDFva4f1pN/vydW1VbW6Wlf1lUZ6dXkttbS8mosGJj86tim3aXzS3bb9EmzesgW5XB6u46wSRIUN" +
            "BEgjidAMoyhYXW25p2aWMHN6CXOzi4h1AiEIvucjm80ikwkQxTGSJEYUxXAcwvYdk7jyiktRKeeRzXlwlIa1UR/EA4vks0qr/+ZJ" +
            "+QQzZRm2Yq2pW47u0dZ0keCLrieNXysdIKJvYqOLuAXgjUeemS8/9NTMvtjadLPZ37S0uJJ66eVX/aXFJcca65XL1WDHjkuz+Xz+" +
            "USeV+qf79nrLU8/0atqYXwWh+eTL7T+L9yCAumifoPwLMz00PbtZcfI0AOzbEI77TQC/eeCp7p47bkq/dO7r79y7t/0V5hfu/x5T" +
            "in6s4OKn6VjUp4qQqFq2ibUmlFKeARI2gIEg4RKBiKTHlgIwEVvhkgQZtgKSFqVVhpSoKRZFnSSKmTJE/k0Hnl9s3nHt+KvWyLIg" +
            "Z4QYliGb9dtGhgDw6AuNK4fd4S93er1yq9cOOr2et7pW59XVFWk0K88L0uXqpkKpvClHQjrZbEGWChVUq+PIZ/NIBSkIQZFOgNBY" +
            "tFsDrNYb42v1FTQabbSafQx6IVJ+AEc7YNaATdBtr8P1HORyOeRGK/ADH+lMCmMTVZQraWQysIGvG1Lyi2xxmJkEFF7jxLxsDNad" +
            "FA+NthUprBRGRJbYkqC0SWysXLVj6oWl0/uuGXszsZdo85fanf5VS8vLND8/7zTqDQyGYa5UGnFGa6Pu+PhkpVKtSlJqk5NwCADD" +
            "YrqpVsL/v5Dy9SDO9y5u2U+PbQiF8qNnWRj3H2G3OKhfmbXixI03Zl/62rcXtzigbDvfOHrf7g02wPs/Bq7ij52J7pHp128RhG2Q" +
            "1GdmK4Tc0Di0ZqMkzRRsECsCbNkl6TjGAFIC2urlu6/b9UcAMH1iPb/WaPwlbbgkyXWldIqK5Es5jP5Gy6z8/cSY7WCklFJtDfoj" +
            "jnVgmf90q9321hp1Mb+ymJ5fXk6vrdVlo9FUuVyedu68NL1pfGtlpDIqs5nMhng0XPhuCr7rQioHUhHCgUWnl2BhfgUvv/QKTp8+" +
            "jSTRAASy6QwymTSs1YjjCL1eG+1OC6mUjx2XbMWWLZMYGxtFqVKGH2yUC2H7sePY3w7S5m+ekUT5Djvw3OKfsmy+ACsUCQyFYG2Y" +
            "iZlcYggGzQcO/TsTu169tf6/zs3PjR05cgTPH36BpRQ8ObmtsPOSS9Sll14+rFSqf+R5/o8LEpcqx/mLd+xN/8HFLfqDYQ8fWryc" +
            "tPkpQGwjOPOc2D8y0D/PNlaOK//zHTdu+djkWj52cDkw/catIN4CQf2NotE7DugccCEIx4IcZhLMaCngNICCtjoUJF1Bbkdb9pnx" +
            "ebDYTCQLJOSLDtk/HEKsucAtSaz/bK8fllqtTqrVbNler8e9QRfdaKD6w4GvrVWCZKZUKPkTmzY5lcpYJp3KIJ3aINiRwkMSWSRa" +
            "nBkq7KO51sLqyjoajRba7R66/T4SrWG0hu+68H0HjivhugJKEaQijIxUMLl5HCMjJXieRCodwPNUSxD/E5LxnOCw98PX1b56oes2" +
            "xayiZ+avVML58yDrM+AAcg4QbI0tJLHeNej1o/VW21tcWswvzC866+vr1Ol2bLFYsjt37nA2b93q1kZHZ6qjhb837Jt/ZSxPCOKT" +
            "AP0na8PnTam2eO8nRBf5on3wvfytwyd2hhE+bxmbCWpoI/6t7kqvURwvXMeIRxDI6buue3cBu081uDz2wuufsyzGQFYLAeYNaXdx" +
            "PnABSDGEQ0SCmC0zW8NUSmLtElEmnS/8f3/oiurSgZeWR80g+QpYjZEQK+Pp6l/bvZviZ4/xZH154T/MzS0XT544VV5aXPUjHSYs" +
            "mXP5dFSolN1KdSQol6rdVBDM+On0iKJgOzMqzBaB7/Vdx/tWFOGe9bUh5uYWcXpmDqdPnsbJ46dgNWP7jktQKFUwGPbQH/QRDruI" +
            "4z4KhTRGRyvYvHkMW7dOIpPJPJLOOH3Pc5JYD3cbm+SCwPvqPZ+t/I8fCJyfXvglw3QzQfquq/5ZqVJ6vdXAWGN96V8fe+PYJW8c" +
            "e8PMzy/YRqNBtbFRsXPnpbRl6yRqYyNP5jKZeZa0WRBtU4pmAZwwRl/DFooEeorst2Q//rXzDR1etE+2Pfnka9nY588blmWb2EB4" +
            "6vSd1+38xvfzmD7+2SJQwmwYQmoBa2JjSZB0L5Cq0sQsjSUhBVwi4VptFQiegHT8Mw0yd+yprTz41PL/6Uj6n+PYbD26fOyf/V9f" +
            "O9x74dBTxW5nmF5b6+Q67X6aSKYy6axxAs9Ux8typFZRhWIlXSxUPN9LGwhK6YTdODKIoiFarZ4fha3rW60+lpc6WKs3UF9ZQ6vd" +
            "gzYMAUJ/OIDsdUACCAIH6VQOUqYxMlrC5GQNIyM5ro4Vevms/8cyJb6aFUlvtcP/UmvrCJG8J1Hy/v0sR7a/Udy397I1APBS6f97" +
            "0ItuSWJb7nUG/3DuVDPf6w+q7XanvLy0in4/5lQqM0yl07x582Z367btPDY2qvOldOL67kEdDTvGGk8SfvP2vbVHHz40///R2lRJ" +
            "2CYROnHR5HCREe5TZ77fN5H1mpqNZsiUYPN9z5t9/GHRC298lq2dlBI9IdgazQ6fAy5v91wAsPCYSBLgMFOOoFbZJq8QuVdZC5JW" +
            "Hrr9xvFDAPDo8+s/02l1f+HUzMno9ddfl/X6ejAYxBnPDXIT4xNBZaTqFUpFkStkkyAXHEvngsPS8T5vNF0uhQvpuLBWQMcWg14X" +
            "CwuLWFhYwemZBczPr0BAIvDT8JwAruMgHEZYXllCGA9RrZZRq41gcnIUmzZVUSrnerm8f8xRtmVZF0gwO4oWlCN6Qqhft6Sfu+uq" +
            "2uC9Sr6PPHNiFzR23vm5HX989mePPtP8t+vrvXvXVtezc3ML6TeOHvNa6y0uV8o0UhvRExOjrUq5NOung3Y6ldrpuIqFy+tSUtvP" +
            "un8+jsL6GQF7TE2x8rw5p1UJ7T07d8UA42IZ+tNnzCwffu7Fyy2LLAzSjkuGjXxJDYJ+HERjhuMsmv4b996762MLez92z0UpxdrE" +
            "MTOzMaB3a6I7JxtOYAaIJFu07rh+x7OPTC8sa6v/fqSTPV/75sl92rC3tLC0td3u6MXF1cLy0nqq1+8rggyyWU9lc3mu1cZRqVZS" +
            "uWK+4afdfzFald84vTT8bbZ8eafdAQuJOGL0exGa6+tYmF/A7OlFLM6vYHV1Fb4XoFiooFJ2kS+UkckaDMI2nJBRGSlicss4tkyO" +
            "Yuel2+H74rE7rpE/9vTrvK3eXPytOIl6pEUklMMgvHp2cz986LVxx/Pt2a7jd6wYsgdfc1l7n3nwmydqbKTf6vQnT56cvbHd6gfN" +
            "Zidbr6/73U4Plhn5fB6bNk3E27Zt9sbGRn7th64N/uPUdP/GxCR/J+GoCpi20H1z99Wb3hzK3LePNAANAL82Pe38wsfA83HRPnp7" +
            "/PHHAxMEFsLVjkLbsOMS9LYo3VsR7GwXpIJcwf9YGyU/VnCZXlhIdda6OWu547j2DatxBRjz0sBaYbZbIa0QzEzCI7BjjXAEw2XA" +
            "gijDlrJCiku+dXh1lzHmWgPhDMN+anl57bb6aiPVXG+7nXZHOE46t3XrjiCbycp0Ji0ymawK/LRKpVPkB34olZxJjNh/ehGnYu1u" +
            "DYcRwgjotFpYWlrBiRMzWFpaRhIn0ImFNhr5XBrWErq9JqS08H1CqVzENdddgXw+g2KpoPPFVDub9kpCJFZrjH/rKI9E0VC7rrPu" +
            "OKInBQ8t28cO/n7tTZ4UknJU62EfwHeACwN43M1WumGv0Gr2t6w1mvnZ+eVdMyfmi2yFU8iXKZvL273X79X5XGZQKhfrpVJJ+ykH" +
            "YRT+qYefaZ7atzf96NNH+eeSsF2Jk4GxUZL+xvNvXCWttfBN22oduily+yH1041G9+I2/XRaC1AZIUJrxTBZX1zsbd7MrzywW99/" +
            "P9kHnz7aTguZP0vE9YkFl/1HjrgjGHHPKAR+h00dOZLpN61TC8rR3r0Tg3N/1210NxvLxnHtAur1NS6XXynoeL3r++VkwC0iS6QQ" +
            "MWlPwVXExhqD15UnBzbiO1mINW34yjDq/sUwNtUo1vnWesuZm1v0Z2fn/XAQZZLEBhObcqlNmzeL0dEq8vmC8BxfaBNbBknXc+eE" +
            "dP9xEuMPIo2tna7GcGiw3gixvFDHyZnTePXVV7G0tIhUKkAmk0E6nUIun4YxG+xens/wU0B5JIXt27diYtM4HIdOuS5+hK3+B1oP" +
            "bxVSZqJhcu+Te3K/fcOxwc/nDPF6PzY/unfT4KHDS9WHf2wuL+3QsrZbjMXbxMIOPHViFEpv+YNHX/LCobm81+35S4tr3tLyKk7P" +
            "LnTn5paDTDrnZDLppFTepHbtvESO1kb/aZBN/zoAhMPePdpEvyIh7gPw6I27qAOgAwAHnjtxJ2t7hRXJLMVYJ0lRPITrg3s2l2v8" +
            "2vT04i9sTFhftE+RFbJjKhwOA5d02O7do+/b/RaD4L037nrz/n9iweWb06fGwkH/6lA0xCOHXlq30p64++qr38b7oUP3Nj/FE00a" +
            "DKeOzDy8b/e25UeefeUaKKl0rD3tmE7GUvemDWLmFQD4/ampMO37TU1EbFyHHU6RIhUI743PffaSVQCYZv5v7SOL+9rt3s2Li8up" +
            "tUar2u8N073+0DOa07lcOTM2lktl0llZHimLcqlEqUyaDSyFNoZyJDtSCaGUYw3+RhQxra4MsLLSxvLSGlZWVrGysoj62io6rRgE" +
            "DwQFIoEg8FGu5JDLbUwtFwsZFIqZMF9ItwtFqYXsDoUUXYD/NgkrpNJPCyEeeeK/1377/qvInr2xUy8u33jg0PzVbMwWtlZa8pqA" +
            "/vd3f/YtBvZnX25MNpr1LzdWW95ave7Pz62kl5caKbY2AIRTGx2Ntm3b1iyXKnGlMuIUS0XOpH0XSL4Ux+3f/eG9hROPPdNosDRz" +
            "gszq1146XfzinjOTzsxEh2cKilEnpXpam0SyjQiIpFIMomBXtiHxLtQNF+2TYQ8dPpwWWqs79+49s3Z6EEpljKHmu+lwfaISuocP" +
            "L6Wbzdejffv26a89c6TmwN4UWzZ+IGyi8dq9ez9z4i2vZaZmE32r0VwmkENEXQhaIGFrlpN1bZIO6WHHy9DKvt03vBkGfHV6OqXC" +
            "cEwTOeQ4ioRIOyqAks6ahONGxkg7YHcQJ1vWW72fOn7shL+4sFLpdAc5ozk9Wh3LjI6OpcZqY06tNibdlC8cxyFjNIdhCAbg+x48" +
            "z2Md87E4om1r9aG7uNDF6ZlVHD9+Gssrq2i36ojiPqS0cDwglVbI5nzUahWMT1QwOTmGTRMjUaGUWU+n1LOui2cMzBXWmJCIu8xG" +
            "S4GBJHRZ4zffKdtw4ND8T2ljfxIshmCyUtGSgJxi2IQTzb0wBFl7fbfT3TZ7ejaaX1jwZk7NBvX6mp/PFdxqdczfecl2e/mVl8lS" +
            "qbrKGv+GJbcJ4k4h+CcI5mXt8z9xmG4nxr0QtkHAgJjXGXFdMB0zMqoJATbG9B1FfYZOhBAiZmYM5Mk7Pnv5+ictobt//36Z37xn" +
            "s1LibeTeCRF5CYf7btx1Xr7dB48e9Zym3gLprXwvJTQ+iD399FpuqLrj1oacJESU9qO7r94681Hs5a9OTwdfuu66kD6G7tuPBFym" +
            "plg9/viv2Pvvv98yMz166LVrIE3eALEgIjbcEEQE6fnWmh2CRY5ZMhiRIBIkkDKwLMiswdrlYTRoSsTD0Pdbcm4u/tKXvjT8+jPP" +
            "ZOE4W4lZSXIFsfDJUVmyotYbRvlBf+A31/vjzVan0u0OvCS22URzEZAZz/NTI+XRXLkyUkgFaQ6CDJEjIIR4S/fHWBhrEccJ2q0e" +
            "GvUe5k+vY+7UOuqrXaw12giHIUAx/JRCqZxFsZxCsZRCqZTGSLWIsYky0illc8Vg3vfEUUHJSUFcZ+iYwQlJHhLZNYKMpVBpNmbZ" +
            "MCJhSVgIR1E6a63ukKECs7jRgiUsthptU+1uixprTdPtdpJuq530o2EURxEZrUlrrYSQKpfPU6lUccZqo7ZWq7ZHiuW/9dnPpObe" +
            "rCBNr+wQ0O19eyfWvvbMTC3leJcatjGQgBksBQ91khBLDkkj8tNSI0p0RETWaJnJKpP4/vp70Vh+P+zBo0c9t40vEcHFOZzLlogI" +
            "YkjanDzv4pYyw+Ad1iZP33nDFUc/Cefy8FPHdwqF2wHSIBARRWyTN6SQ7xsQYjZSuH79zj1bTn6Svav3DIvOVBPOVm0YwPMA8ODz" +
            "R0cgkr3MVElMIqWFT0RkBQkN8wf3Xrerzsz05CuLkzaJf4IZLNuLz35x3z794NPPX4FeVBajo+brx469du8NN3QfPvRaCiTSd157" +
            "6eOvvAK5FM789CAKRxv1lqqvrfnziyuppYW6J6WbnZicTI2NV6lQLHEhXxSpVHbdc4LfsKC/miTG19qAwRAkIKULnSTo9XpYW2vg" +
            "9OkFzJ1awukTq5g7tYowNLAskE4HKJayGK1VMDlZxfimMsbGS6iOFpHLp7rK0f9JOva4csmzZrAtDiPDMJIEk1IyUSStq9xHf+iK" +
            "rUuPHj51uzV0W6KNIshAENKakrJk5wEW6iBre8oYviVJklv73T6fPr0kjp84buv15Va7tW6lVEGlUkK1Oort2ycxOlrlTCZjXc89" +
            "7jlOg5Tzx+cCCwD88N7RE8AGO98Qbuf2a8e/+QMVBxBtzFec41UJAAbsSIkrzvcWy4aJkCjl2E/KaUjHscyRZhIaAIzWUgr1GfMB" +
            "jlAKqRDHRwF8usHlbdULZvHQc0cmrOdxrmvaSU7OWGmkdDxhrAmEksyWpBDkP/HS6SIRNWdmZlaPt/XrW1KXTM2GVH740EzJ2uGE" +
            "spRxpesEIXdAdNJ5YeZ1Y82f/sYzJy7pD4b5emN909pqnQf9oQijOMNGpEeqVTeTzjrVWk0WyxVKp9M6lQoGriM1CfsZBRkTCXLY" +
            "86IwwXAQoddrYb3RwuLiCpaXV7C8Ukd9pYVOc4NWslBIoVQqojJawWitgmq1gnIlh3Ilg0IxhXwhjVTak0rFvwUyfmYQTK+r4V+X" +
            "jnc1wQYEtKSwPUCkE8OXPfzizBYWYjvgfFtxHDCEK1gUYcVdUZz8fBgO/0qn3Rvr9np+q91Bp93FoNfTOtGDdDrjpgJvkEqleKxW" +
            "kyOjVadULCXFfD5yPJcd15GOdP/D56/N1c9NsGdcl4IFh7LZhtm7d0f7135t2nnipdPFW/e8N6scM9MDDzwg7rvvvk+lRpAEGGc2" +
            "6nfiEQC2n2j5HCElM/gDkWaTtSChPvH3631d+KkjRzL7du/uPXrotasheDPFQx4Gzupdey5/6nzB+dRLJ+6IjL7sydfq/3nbtpEu" +
            "gG986/DqLuuonzXGKIE0+W7mZRAaUaJufmR66QrEYtqydQb9/t2ry1331VdPyJMzJ6XjeJQv5p2xiTHeumWzLhQKxvWdoXLcM81A" +
            "JoiSoU9C7nYcr+m4/r+0Cb7ouu6d9bUWTpycx8kTczhx9BQW55cRRjG0NvB9D4WRNCYnx3DJzu3YNDmGsbEycvksHFdBOQQlgSDl" +
            "gEmn4iT8TySgm044JeANXSl/XwI9llgWhBM6Sf6esfhzQhCB1FCRmNl33fgfA8Bzx1Fbq9fvabX7O+v1hrswv6hWllbd+tqq7nY7" +
            "UaGYCyc3jbUny6OtQqGgi4W8zuaz867yvun66hohxOWACY2lCoRInb3Oj0wvbOae/rOJ1hi6iU1MvvHIM6/+9zOs/++LMuHJ2dlC" +
            "6ZKrx/A+pG0v2kX7SMHlwAtvTPBQbgVw0BIJMGkiqZjfPnW4f/9+OXLF9SM2Ys8Yu4Mgoo4k+ub06lgiwnv7SbibWGQkJFm2vwsj" +
            "niPpbjGJ+SvDYRSEwwjtdtdZazTS642m3+9GMh3kkc1lURopydpobVgdHQtz2YwxbI0QcCxDG2NkFCUI4yiyZlg2Bv+o0w5lt93H" +
            "4nwdp04uYH5uBYuLdbTaPQSBj3w+h9rYCCYmqpjcXMPmLeOoVisolrJIpQOALUgSiBhs7dPWJC0hqWqNyRLjHhb0nJDeqxp6lrQc" +
            "BezfUkTfjkkbWPXntcVoEsX/8PcePb3c7w/d4TDc3m533E676/W6Pa/bHag4SRAEKQSBLyrVMiYmRnlkpMylUpEymVSS8cW/vHXv" +
            "xOzUkZVH4m58pZTiJljTFaXiCgB8ffrUGMA/wsQjQtIMCdkgQhixdT7IAgj7fWEgnYtb4aJ97OASymjw3B985ikAfNd1l08/+eRr" +
            "WZ1yan7Grnx1+vVKAH2ZYRFAWDkchJuVVK6r1KO3fWbba1MvLN0Ww9wThbqiNQvP9fLSSf3WXdeVvgEAjzzT+cUkji5fbzT49OnT" +
            "mJ9fEKurdSeOE7lt2zZcetmVKJULNp1Nt4K0rzzXCbS2BgIMFsJ3vfvZcllH3b8T9fvZldVmvl5fp7m5ZcydXsD68jo6zQGGQw0D" +
            "hUw2g/GxUUxsGsPOXZux45JJFEtpeL5g11OGVIJEG0ghSEKtCxI/e/vVzkMAcODl/pcg+D/YxLTAuA7G7gVIWzYJk4Ck9B9/4brM" +
            "c0++1lvrdsJ/21hrlObnFrYvzi3KufkFtFttwUzS9313pFp1x8dr/dFqNSkWC50g5bU9TzT9wI08131Webxfd8YWAeBMP9EzZ/6C" +
            "mcUjz879JCfmOm1CVzji8GR22389I4yFg7OzwVenp1M/unfv4H0vAuYf6HZ/bewnJucipGuMji6Cy1enp1Oeda+8+X842pv68Ve1" +
            "1l7nlr07ZgF0AeAbzx6bTJBssjCOsMIFRA4ERKDSQy8sfE4z/1hibUEbK5lFBeT4TGL49YOdX4iG8c61euvL6431zPLqqlhZaaDd" +
            "GSDRzL4f6Gq1hm3bttlcPitdz/9NJpNjy3850bpjrDahNpl2u/PPw/4wXm80S8vL9cLycp3mF1cwt7iC1aVVJL0IxBKel0ahUESx" +
            "OoJtWzZh2/ZN2L5jApNbRtjzqWU5qjObIXPiMUMwhLQwLElufeTIYLNgWQSZewlCsECJGNYyiBkmjiI2Witrhv/mdx6eHxx7Y3Fi" +
            "MBiUlpeX1fLCslhZqaO53qYoCnUqlUIQBKiUyvGmTRPJpskJXSqX/1/ZdOpErNsWAG75TL79XqVEZnsZBEsQrVuY6bPAAgBRk8ph" +
            "XG283wWQhEqk5BlFuh9As8xWSNr0+PSJ9Btovv79bBCcnl5IdXlwiWVYou/+vKan2WnGr19GRKQc5wM9IASBwjgc3nXTld+zkYDz" +
            "nuL+/ftl9tJrrvIMZ41AhXUitLVSSJVkUnj4lssvf7NN/GuHXtnikLheSJVYTfMQyhdCfNFaKpjYpAyTEJApITyrlLcJWrntZufK" +
            "9VbHO37saHLyxInEWEulUj4pFgs2k82ZQjFnRypVWyjkSQgiy1BSKek46vU4SjYPo6jcWG87S0urWJybx+zMKSwtraA3CBFGGpGx" +
            "IMtI+ymU80UUSyUUq1WM1DaGCmtjZZ3JOtZP0YqQySkSpmGttQThMUMxk89MaUDmwDBSykAolZIkYgL974LUkJh+Ogr1TYN+n1qt" +
            "llhdrXv1+hoajXWsN9Ytk2VHKpNJpXU+n01yuVySzWZMNpfR2WyW0ml/JeUHTynH+Yd33pBvnHvtM1dfre7d9fYBs1+bnnYuQeVW" +
            "EpTloTmMlMwIxzZw5da1aProtdAmT44wKWSPhyr077hq+/H30+/w0OHjVVckm/ftuXz6kwoQDx496rkduoc2aJg/sJdFBMHWCsO0" +
            "6Er6QLo9hkDWwP2uvBUiwdoua2WtK5zPbQj/fTfIYiUpzAmN2GizSQhhP/g1IWEMNe68+XtHy3Bez6W49co9VocTEK5VhvsxTJBo" +
            "Q44gX1u/xsyDxwHaR6S/eN2Vp6eneXHvtZR8hVnc+vLKCEyUWANmS8TMSrkKDLEYDsPrwqEZWV5Z5YWFRTs3NxvPzc/G6XTKbJqs" +
            "JZs2T/DY2NipcqX4iyRcY4zOstb/LA6Tq0DkKenl4yRJtVoDZ/b0Kl579Shmjh3F/Ows6it1COXATWWQzeeRLxQwWq1g06Yx1Gqj" +
            "qIxWMDJSRm2sgiCQD7EYBtaG1iBaBuuelApMHMAiYIOEWTgmMaE18KRSwmEkkK4PTZcnSXhpFCb5OE68brsr1xprmJudx/z8Ilqt" +
            "dfR6PZEv5DBarSSj1ZHh9h3bTG2sJlIp71+nvGCDEMqYrpYrHR2nf+mRZ+b33/HZieMPPPAAlbZf/yXT5PXpaX7qXN3nXbKcjiO9" +
            "V5DUKj790L7P7TsNAK/V69mZRH9GW0sOWakpXpeCtjw1hzkAQ1w0MMOChBVsxzTEB336EsGmvrvvZ7CQWwUJ/q6BBQCEMKR1zRgZ" +
            "C6k+nMgZQQjBdmpq6ruupu3b6LZ/d89lill1Dx1yA5G5UrAJiIhYMsMIrSzPxKCKhRlho13he66wqiuNebkdcpRJqx82WmzTQEEK" +
            "VQFUWkBqy8az2hYGQ1NdWVkr1lda5V6nL3q9LlmjY5IiKeSyenxiPK6MlMJ8PtvK5/yfv3VP4SQAHHiu86e0oV9npozrpp2FhWW8" +
            "fOQIjh6bxeypeawuLqDb6SIKI+SLRRTLI6hUR1AeKWN0bARj41WMjJRQLOaQz2VgEfaVY9eksqdIJvMM02I2ibAApFQEkWGWWbai" +
            "x1ZexkxVZlJgdvr9MDvohel2s4u1tSYaaw0MB0MkSQKijcY9z/Pg+y6y2QwK+XRcLOQ6hVKR0ulgPnDUz962N/vyRr5pvswsfznR" +
            "0SYhsEae+FedE5Mzxa0zf4GYs4apR4pebJ187rn77rvPfOUrXxE3femnd3nIrt123XjjbBctM9PD0yduZpNcSiSanA6+6SXG3nb1" +
            "1vb76bR96PDxqiOSydv3XH7oB9Vz+W69ewsKPtqP/LBVZPnm+8myIZbRW5/3wSNbIrZW40MrMBIRweEwj51Te88zTa/OvYH2yNHL" +
            "ApEdabYXn37l8ccHt/zIz2x1hM7/0DWXHSYinp6eXlsy3jhb5MUgcYTCFke5qWxARxJtrgyjOAsSOeF6ORKUIilftVpXOr1esVFv" +
            "h7Nz8+3lhZUuW4aUMjVaq9nNmzejWCjaVMrte74TCSEfjfrhm5QAd1yf+90Dh8Lt1vI/iZMI7W4bS4uLmJ8/hUariX4SQ6YCFPJ5" +
            "1GqjGJ+YwGhtBNXREYyOllEdraBczkMI84aQ+MMoNn82iod1F9T3HJEwKNYJJ0aAHCEcQEJY8Q0IVxngUmvgJIn2h2GSbTaaTn1l" +
            "zS4troq5uXl0Wi1Yy/D9FMbHxzA2NoqxsRqqoxVOpXzrOPKkYPsYkfhaEHgnPn+1f/RsUvaxQ/Xbo2iQipPhvOOIxIdK3XcfmYcP" +
            "vfY1sLiTE05B47rijmsIwFP333+/xf33v36eG8wAvn3gpRPHn/i97fUrv/yKyg2Reb8t/K6vbTw0n8oelz95Zt7l/x/8FjJDkJTB" +
            "hwcXEJjo5Mwr9K5hkWhFVSgxQSSGfjZrb7jnJ8ah9PbEUP+BV15x9u9nsy5e3SqSpJAYrQS5KTBJAm+yQvQFK08qBEr5RpD76xD2" +
            "84NB/9b62lrn5Injw+XFVQ1g4KWVzaYzw2w6r6qjI2J0rEiBn1KCwEJSIAlHtMu9h6Y7P24Ss1c57k1EyDMzWybKZDLYvn0H/HQK" +
            "nW4XUZjAcR34XoBSuYjx8Qlk81lkMml4roDvK/iBgmX7H9a7q7+eT2Vug3AcQCuTmJRha5kJAiDLSFnYFCz9VBT2a91uP91q9vxW" +
            "q+N3Oj1n2ItEONzokymXKxgdqSKdTqFUHkGhkEehkEcmEyCV9ozrKMOEf0Lu4DlEyZ9NbP/KAy/Mfgs2CQ+8cNIDia7j2JeFFAJE" +
            "hoy96slDp9duuW7L4teeOfKQ66jPG208aWjL488fX1s9/vzJs41ujzzzatn1RC6OYwIFm8FWUZzYz39pRjXqOPiFfbvX3+8CiUMl" +
            "XMnq4sb9kxs1fhfh5ru+XwHA1MyMz+th1cDGADjr58eNicesBrMQomzkjXr7KyrWXEhim2VIH64jBDs+jMwJEq4l5FzXzXrK/w0J" +
            "+XovGt7e7fQwPzeLw4dfMAsLc4NLduwId+zc3h+rVqLq6Oggl0kPXEWPSgWr2fw5C75MkvJdE1weGv1v4linjaGU7wkwg5gt8vkc" +
            "Lr/iUmy7ZDOiKIS1Bp7vIwgCuK6zbqz9p1IKKyU5vufcBbJ74qhXB+Oh+27ePJw60vlngvCFRGOXTrSxhjIMQFsmJRFYwI+GYdDr" +
            "DZ2VlVV/aWk1WF5aUfWVNRBJ+H4KlfIINk9OYnxiApmMPysl/YbjOqHvOolSkqUjYyJNQPwc4hgAytpEDjj+IRKiZaHXHWFfz3Ph" +
            "W3HNcH+1M2Isrg45qQFY/OINu5e/+sSRp5XHVyUmJBbOpZmrr549+3gSys9EYXwLs2TmyBKxtZCQnPjFbFAC8L4pDpMoFK4vfsDB" +
            "5bt1zC5i74e6ag8ePerpZvQZKVEiFjGzVZZ1VcrUMUHhhNWmyhaetSwUKC9TacksY7Ddqoldq5EWAtuEdIRScmkYD39pOIy95nor" +
            "s7S8qNfWG8hkM2brts3dyS1jjU3jI61iJdPN5lSkXNa7inj9+EBfjijqs1HzicU9YPVjxppVEiJPghOGlUKQK2A91xfCcTyZslJr" +
            "ExiGTXzPM46rjKNUC8KOSpf/2+d3pQ499lLnM8baAhH60OwAgA71I3Bwg4CTZUNpncQiimIM+kN0ul231x34g8FAJrEJ4jjx41jL" +
            "VJCisbExeJ6PVCqDcqmM2mgVlUoBmVTQGqumf12FGDRtu2pJJ9Z2eN9Vk/Mb5Ud2+mr5nyRapxRhTKq4K+DEEaJT5/DdzH7tiZe6" +
            "hYp8MzGW1fVFzlQm2VEtYcTKk//3zjdjWlGiFe7IV6ymoWRbS9jmJFuGROTCfKBSq5SC2Ap5cStctPcP1JLYWkEEElJcMEOu3L65" +
            "2Qq4INJGJ46QKiZmJ7HDrdIiJ4RIWbAD4WQAMcymi7/r9ythg+b/ng6TSc1GkLApl9SqI/yv9Xu9v74wP1dYWFwUK6srIVPCmzdv" +
            "MaPVYlStFYa5YrrrKGedWTNbjWPd+HbW0VZr0DOWfTYmAFRGQKw5rptIgRBCQwoykkhpa0gnRghASCYDEonjmFgKtomJhYntF2WM" +
            "Gw68GJ1i8HZm1oAoCSFvn5rhY7bdv58ZXyYwEUlHJ1b1Oj0sLKzwyZmTtLq86nR7PTCzrI7WxNhojTZt2oRKuRwFQUCe57Hv+zbw" +
            "3cSRalUqzavN9X9PbGOQTVs2XSGo9+jhuYd/+OrJ/34m0XV2pP6VC92IL966523t+rfddps5tLj4wt6Jie9ohjszufz8Gaf09cee" +
            "eenamHWJhO8lrveBypKOlMJsKF9+wo2IrRGM99/wd0YT6weyQdAYQInvxzdLYktdFqJFBAJRDLxqzu/vSamEDm0EkIDVEk4CJl8w" +
            "59iKtJWU4g3/u0TKnT8r2vWN6flpqdQ1rE1iNXndYX9yrd76W831ZnlxcYV7vb4JAp/T2RI2b56wY+MjMghcdgNlwDG0ZkhSnra6" +
            "RCwsQABbweCYLbehJEklB2BkiSi0zBbEgoCYpGYwIAkQkmIhRUQkQmZTs9Y4RFIIqBmCfIiEUIC81Vr+64PltZ8Jh3F5OIyKg37o" +
            "DvpDEUUxRVGEVqvDOrFGKYezmRyU43CtWqWxWo2rtaqplIp93/cgpYQQIpGSX/LY+cuJCP+mZX2JtXpomZeEsH2QboIhjx5lb9cF" +
            "dICYmQ6++OJIrLXdt3fv2gUSte/dZUtg/RQNiJwyYFuyMdv4IEsljoikcsQneSP14pjLSPWtsMkHAQvLUMQUkJDmuw+NPpInPj6K" +
            "47Df31NhQewaIM/GEDPizOar0zgP050ydrBkYh63lhmBY4UwwkKCLQlIZiJxmEndyjBlGBo/8MLS4h3XjE1Jg6ek690kJW4e9Idy" +
            "ebnuzi8sqHazlQzDAecLOdq+bbsaq41kgnTQ8X1xgoizbLXDhgKHXC2kdAADEIQxgohJE9GAJA+IjGUTCkvSsxYaYANYZubYGG0l" +
            "SRauaiui0wb8FCC2EPNPC4KjhJPyhfMvbt1TaALAt1/lZ1ud9t3d1uCq+uq6s7JSp8WFJVpeXoGQEtlMBtlchkbKo2rblu1IZ9I2" +
            "m05HmWwamWyWHSVWHU+ekCTqJKgAGEjh/N3QLLUFZ7JMZo0EtyXZHpHuMGyLgfTS4PT4OV7L2+zxV15JWymziVL00OHDw7uvvrr/" +
            "Ye+2Jm/BcaOMIBpcqOfgQpYWRIkwn+iw6L7du2NmPvDAAw98oL7WfH6Xryq568Dx6He1myy/6Q2SsgT7YVUzzHcFDkK+9d4NyWOI" +
            "C5WgzfsGsQ9+MGQpYCDFRIAFu2RvP/D0Gw0BOwhjOStUbDrzr7YVSWkSRFpYnZBxlCHpCGZj43Ao/VQgpVpE4mhF8Jlpi2H6hYee" +
            "r/+okO5UHCbDbr8/vrbWwNLyCi8srrhsTZJK+WGpVIk2TYzzSGX0913JvxfZ+FLm6C5tjCYiCUUDw8YSSWEJckPalfvENgSRZrYx" +
            "EdmNS8jMLJhtnAhIrRRrEHxiWqY9237vTiL92EuzkxCiB4lqktjsMBz88wcem7FJYoLXXn+9GEem0O32vVazj/X1NtqtPrrdIYJU" +
            "AJBEOp3FWG2j4a5QKohU4AYk+HUhaQnWTFgkA9JmFWRjEnwcrcNH7ty3Tz92eO432NqfIGlXBJumtUlHCNllTiS7F84E7tu9u/dB" +
            "Eq/vZmc4Up/7QY70PyS7Wp+npg5OZTb9CJPxPmSIxFKY8Ow2tAxPgL4vYHwuKJEiYQAfsBd4Lb1PEPkQpyLeVmpiw4YVaMJCwnWx" +
            "zVjHZDZf/aiaVLX5ObdetSpStNFWI2NrlJUiEKBU3Da27Ln/qUnyKpLyVmtxpzG8zcLeHcZJ9vjxGXn8+HEaDgfWMlCrjmDrti1J" +
            "dbSi0un0t0dl4d8tm8bfYrZXWcgWkRMSGbDl1Nlxso25MoYBaSE4JDaxcCiUBA0itcE4xhCsJDHPq0AeigeDpqXcdfqlU3/5mVfn" +
            "f+eGKzZ98+Cx1sJgkPxirzvYud5Y37SyXHcXl5aDVqub1wm7ghxkMnmk0xns2HEJdu66DKl0gHQ6QD6fRz6XQZDy5lxXtUlgQRCK" +
            "bHXW6MRajnIE7CC2fWEw6RcvKwFYlTCrhs0ya9tjobss0dOwWjBsHH3yB9SsZbbM9gcVlF4ZGRF/kvqUvx8hkxCSCbAAAwS7ka6Q" +
            "e9Tll490v/Hsyyelci/d8LSkAwlPGJVnI9wk6yR790wMADx14Knlk1aqL8WRLnS7cWa92c4tLqzKhYVVDnzPlMtFUx2tiU2bJpfL" +
            "1fLf3HdF6lki4ocPryo2SDGRZascFqJPxIYBzVZHBAyYyZJgy+BQKDEg8MBYo11HKGJWJMgxlua0T9+8c9eu6MGnj+akJzbHib5s" +
            "ua9/4XcfPxHNnFh2pHS2tprd0sLicrAwtyBn5+bdXrcnHcdHPl9ELptHsVhAqVRBsViC7/sI0gFSaQWTmL+brsp/fdMkksdPQZlG" +
            "+y9o5r9mEa1YGy1I4jazHUhFS+0wCQGgrXsmkO6qFKYrLbpGIiINsmRdkKRP+mIcAnA/AMXiRfvBBRYmKy80w3rmAfT+PD9mFlZX" +
            "FQAMHd3Nsusw2CXLLgsZEJBjyNUvnsNmZpzUP42H0RXNZk/Mzy2mVlbXnCg0tGl8MwqlvB2pVjAyUk55fhrMfBcRPfO1l04Xmekq" +
            "zbLMMCmCtNaQJuIYBEMkB0KYuiSETHYohGVjtGFBYFBirdEQDsGnr929Y8cKAEwvdCrN5c7PDbrDK7vdvrve7F3W6w4q3U4/2+sN" +
            "vGiYuMZYJYSkndsuQRAEcSaTtel02uZy+XyxNEKO48JxnKHjOdZRasEk9uEnr5P/9H4iy8yCW72/YMn8PHNykqG7QugFIbijHPmq" +
            "4NZj9954TQcAPOWHRHqdTDLQUnXZxExSmHgwOBWMjsYXl/xF+14BybkNBO8NLO+dTCYiYrLnfyCad4al5vxx0jl5KgUAGcpVAe0L" +
            "sNIEj7TIkqAiKacNbJB0czH5a8Ph8MvdXuStrXbEsWMbjPnj4+OYnNyCWm1EVEbLSKV9V0oU2eIvPvZa/0EhzCAM47JlVmCRs8wO" +
            "swQRhwTSpGyXBAnpyC7BHGOgB0rGrWHDpEPDiIRmpTtq70OH5wXHwp07Ub86ic21/e7QbzW7mcWl1ZHV5Ua+sd5yOp228F0PuXye" +
            "xsfGsWXrZj02NqpzufyMcNTPOZL2WisqRHLGEL+UCtyy1r22dAan76dROzXduezRw61/YE2SZaFPQug2tB5IZdZIUFPo6Fv79l7T" +
            "OnsR21ftaOReOLLoOAS2iQUQxb5/+t49ez41pB3yB7Rc+4NsTFaQkOLc5Ic8f/r4zOa35wWBc8cLreV38bRZCSH4nYCSGH5be7c5" +
            "51vU1KHX9mrWo8zaMoTDgANJGZBTYRJfAwCbG04YS/+o1wuDhbllzMzMYmW5jl5vAEd5KBZKyOWKCIIUPNcFwyjLiWNi/RvMuqeN" +
            "ccBWWwufQZ4SDoSEIiABGWONjRO2AuDLiLhDQgohpQ+rBiaOB4NhnA3D4Wf7/ag06IWZRqOVGvYjsKa0tShFkc0Ffl5MjOUwMQak" +
            "M74uFsuqMjKCXDYY5HJZ7XhyIZ1SfWviJxMT3w0WlwhSPxbH8R4iDEzihwcOr09pm1wFmBSLZBVk1oWwPUE2YqaBYHF4396dbysb" +
            "30dkHn3xxVBrGzCz8IrF2Tu3bfvUAAspbRj2ok7Rp9F7sW95GRuFmwuFSRYXSvx+2O87Hzi90y9SCcw4gQ1beNoiQ0IGIFGQcLzA" +
            "cZYAwErxk6zJW1/v4PiJ05g5eQrtTg9EEq6bRi5XRiqVg6NcMHNXSPXL1ur/WWsdaBNpsE2ElBscS5Yi4bCQ0lFEcJgpo21CcWTS" +
            "1ui8krKmlGIhHRdW6eEgTlrrw1S93sitLK8V1+rNVGOtGURxjLSfEulMLl3KV7hYKtpSsSSKxQKnM4F0XedZ5bgvOopuEpLTgB4Z" +
            "DOP/34ZCtXDA1iNKrAU6gLUsyCri6wHbZrJLRKbNnHSlkMe0oFAJPXvHnp0vne+ix0nSUb4/RBgCW7fqi8v+on2/7e2jqPZ9hVYf" +
            "yHNisBDMArDmApV5ZdgaaYXHpAoQVGJLaZKqxORWw8j56UcO9W2n1fuV+kpLHDt6GidOzmFtrYNCYUP6olQZg+ulQcLZOCGiFMP8" +
            "bWuNG+uILWutJEUkhKMEhQSOQYYtRIaMSDMQGIO01pJ0YmVnGMrhIPSHg6Hq94cU9UM5HIYySrRKIlaukxYjI4EEcZJK+TqbySSl" +
            "fDHM5/Mil8tROp1O/MAlx3HekIKfMDBVsK1aa4fM1jCIYc2QJYSUYijYGiYEIDtgjt+QsH1rbUxsIzjUTxXFH9+8eeu71hvu2bt3" +
            "6eJy/h6GAMz0+KlTnrckaR7z7+s9m7AJL7uretZ1KQhB/CcSVN7dNoDlQuHSe7xXsCVmywzGBWj1FIFIQLqGhUMgx4IcAekRRMpq" +
            "+htJYnL11bXsa6+dwNE3TuPkiXkwE3bt2o3du69EtVqB47iwlqG1BTOkcrBZa1O3lhkESKVizxWxIPkaSTqWJPGPJFHIxoAAmWWL" +
            "FFgG4SBKryy13JWVNbkwv4j6Sh3WWkgpUCwWMVIZwcTYOArFItIZX3m+0p7rmsB1V6SSh5VDo0RcEsIYZt6jrd1DRK8TeJEEB4LJ" +
            "GjawVidKqMQS/6ovvHYioqvZmhsl8SkQZ2AQgzgmiDjqeG9i+/Q0Ow11oujLodeNY+E7TnjHnj0rF7f/99a+fuyYK1u403rGKXH1" +
            "feHEkGLarvMD6ujIQn0/eGA+IYBiz+uxvAUu3ztTQjophl0m6SxRgrsIlBaQKbbIR2Hi9gZRemVlDcePn8L83AqSCCgW86iNVDEx" +
            "NopCIYt80QEIiGILZo0kSWCZfSmlUI7ylMKSVHgyMeHl8TC5ctiPudvt28FgGCUxF+OIRtiSG4VGtFs9tNZDRKGEEGkEnoNUKkCl" +
            "UkJtdAS1Wg2jo6NIZ1xK9BBSiNBV/Kqh6P/Q1qxL0I8CyVOWUROEHzaW/quUlBNs/zQDgph9KQmAfUZKsWTRKrKlRBAvW2OJBLrM" +
            "NoG0MayNsol+8+5cdx3MHx1q9bKDatdJrdfiBKM4o3d90b7HSWchFIGd9w0SDIBMXpDaYKK7CCwfuykYMZvk8IIbOpdC2AyRShHL" +
            "tLGUj2Kd77aHcmmxjlMz82iuD1AqjmDL5kmMjBRRrmTgunSSGf+FgILrir+mtRRRHALEMkj5Rrl42HHd39c8yIS9+Mfa7a5bX21m" +
            "Go311Fp9zW2s9fJRyL7RDCIH6SCLTCqPyU1bkM1kkMumkcmkkM74cD0VZbOpBVeKlwFzyHHoFmuTCW11iqD/JyL+N3deN/4vz57c" +
            "1JGVR3R/eBsLuZfZrgmIUBAOw1ERbDIKrX9KE1zNcURsW0JQDwxAgNhY7bjKNKh+TtKMLM7M++zfv382k7n64iz+xxkcMT7QIKIQ" +
            "8oyuwZ9ELix7geTu+XIuHwaEzgmFzv1sMoBlQEoo68dH7921O5qeXjjeclRsDacYFDBTOhzGbqvVQbvVQ7vVB1uFkZEaJjdPolwp" +
            "wg9cKGkdJfHNRNsvGwjEsUYca1iEnBj2mZPrtY2viKKh0+n08uutbqnfHpZbrW7Q6QxFpx36OmEQCQSBi1Q6QLlSQLU6ipFKBblM" +
            "CqmUD+UA1uqG49CDJOJ/F4WdvpBehYU1sGbeQA+EwiVTMzPPntU73rd7tPfoM6dnjI02SSnbhsPDd+299DUAePj54zvByQ+D7CKM" +
            "jiGEgqVESMnWckdKIWPw0imtz9urcoa46SKD20X7xAPL981z8WQ6B2C958gdDFskEhKQAVilklhTt9NDklikggwCv4BtWy7Bti3b" +
            "USyUNqaShZi0jCljBdqdLhIdgYRGb9ARjeaK02rVRxrra7lWu1fU2uaskSXPzSjPDZDNVlGtppAOMshk0ggCnwPf7abTKRUEgQp8" +
            "H0oSgyIT66QNmK6NcAOE3gqiuuE4BTLzLLhFzH0YjJu2/TOPTJ94VmnTvO2GnQtff+HYqnD9/Xft3vw2djanKOeSZvyaIJFTntMh" +
            "iwa0WPZUyj70wGTr/vvpT0TXqiQitp/swcVqp2NbyFzEjE8RsMAYKGhsfeKl0+3YJiOClGchPBIyC4IXJwn6/QGiOIZyFFLpALls" +
            "FkGQQhJrNJs96CRBkmj0B0MMwh6YEjguoddv6uX6fLRaX0pWV1dVpz3MSemXAj+nCvk0sqkUKqURjNZqKBUKyBdyCALHKIWvgvXX" +
            "QPJVZW3XkP5lbZKbYOK6tUlf26QnGCHAPSVoRUiOiBESsbWECIZYkC5aEvZXgMX7r91VP9+579u2LXz0xdeWbYL1Nd++cd+e3ef1" +
            "UB48etTLhl4qSZLtGiAyRIkyp+69dlf94MHZoC+TyTtv2HH007oUUyl0k1DMfhKP7eFDp8cFdKXJyAkkP9BJ2U8hsBBbEgzDF6o2" +
            "qThMdiSKdhKrMkiGzFShjTL2qtbx1jiOKA5DhMMB2Kxidu4kwrgDEgaMBGE4QDgMEcYR4mQAx2P4KQU/JUPfV1F1ZEQXC0XB7CaB" +
            "l0E6KCCVyiGTziCdSSGdTsPzfChFYKuVMeYnBJkrhMAhgP8nsPlNJU2aoFmz7oNsn8AxMfdB1CcmIxXNx0K/IkOKm6lk/r7d3wkU" +
            "zCwefvGNLQhDsKOkBw9evz578803f0eZeerIkYw1qQlOkqruYHKIOGWNqEgJWIAcI6OpQ6e/1YPpS6bdAD614HJGg6r7STw2JZJt" +
            "WuMzsGwg0f5EeHqfSIR7d1B5t9GAD9vrwswCAmAmFsYQNoi5NqhaCAxmVhpwhGGPLHuCTExKxUQ4TdaelBK/SKQVKAEoRhRprK7O" +
            "oT9oIgxDDId9DIZdDAY9GBvDIkaQcpDJer3aeHl9x65tYa02EqWCjEqnc4N0qtALglzBVT6Uo0BEADGMTljrWBtt6sYkq4JsR7pi" +
            "ExH9ooR+whCmGOYasO0Q2RDEWgjESoBJyDBB8I0v7Bl7Vz6UZ44dy0AnOy1oaMKIhG8cobIRgLm3AcvMjJ+sh7cDcd6CfJNoaLaC" +
            "SMTGSpJCgIUUBuZ2AQGQeP3twDRTG/YS5Xo++36/c66A3EX7YBYnCStyE5bQxgDy+xi8feKSawYw74FyH8eENBERK3ZhEZ79/1n4" +
            "Va5wUsYah4QMBEnF1v4xhLmZFF+bzQfzW7dN5IWknO8rkcSG8vkiPC+ANQVobWBsBK0HEJINCRu5vuqn095KuZzv1iZqppDPmiBI" +
            "DZVym47jD5UUHSIjpYBj2SREnJAyA+YkBOsuCbsCNgOyNLRSTFjBPwm2oZC8wmwTAscQgghiIIk0C9u9a0/tPYfqhwsLMecrPeEi" +
            "L7SCJEXWl+mpI0cydiAntLSjSgUraOttDMoxsxUkNAshAWEEc2+DLdRuqNVprEhHvAFrrjzw1Ik9ygGzZdah3aMEPNgwMX316pEj" +
            "R468CmB7GL65FA4B+MvXXaffr/zH98uYmR5//JQ3nEjedpzBgkP1+nPJWTWC78X3Pvzicop0b2KDJAwgIX3L378w4GxtxBJJwfa7" +
            "Y+4THwHCSbDgswJr39nEZi0g6P0fjrWAZVag87fbSkma+C2n7Vz1bRYQCWxAsIYMJUZCgQB69IX5+1jbq0mqgJk9gogsixpAKZ0Y" +
            "P4ltbrW+nluYWwqGw9BzXRUq5aak9DwphJBKxI5LTccTPc912fPcoePJnus5PanU01LhFcdzmqOoHVk1azeC7W1E4joCbcy0EJih" +
            "YzDFzNYIsg0i02VwzGAtgGRDMY8NMVsQJcJBKzHy+Qm1ZeFVvILzhUHns/37WRZ2vD7qCLgJ8xYmWVIkCeC0YGbNJJjBJNjCsAIp" +
            "ac+w7shzHWMCMSgRFhYCPrOVRMKwYAvLhs9AtwAPhEKXAWaYBMZoba1xHSItnEXEqpHVhm+4YWf3EwM0zPTgM8eygdcXNvFHCXK3" +
            "FfQ2EBGWJTGfaA0Gp74Xh1BO5apDqYuCxFZiCviCkYh5X0/qj7RZzJJkYT9yWtAL96u8C4Aa8a6//6DQyxscIXT+a0gaxp7/s+3b" +
            "EjGJABIAUI1jE79X2rogmO1NRMIA1iegA8sDxxHkKtWsVnJpJbSK40QIKVlJwUJKJaWCIwULJWMlRaKUIx1HGSEpkYpOEXn/cd81" +
            "xdY5h/HoQy/MNySEYGtJAGyJNcEywIaITxB4BEQENlaBtLY2OTuNSZIsmaTvd1MP3n7z5g9MAfTl+8g+Pv16vO+ayxa/8ezLhhy5" +
            "zWqbCFLQbOWZZwBxQkoKscCWWxIShjQxueKtzWW2sqAsBBgbvDQxw37H3TQWPpKNyXNmYpIqlg4lBAAJRgVrtysofuWVV/4IwCeC" +
            "nmE/IByFz+skSDNLlhKgdwzcsiBoQ7ty2czO70k4RCxNYk6REvyJJ8T5ATI64yWeP8Ti93DsNl7AJB22bInYqPyuF31rRiqwUEJA" +
            "E5EBm4QI8Rl2mIGXkp2qWxywhcNMc9bGMwDrjU0vlHL8zwkS0rI5AGENBFtrhSNk+LlHppeIiGZZry/cccPl64+Z2ary8H/2+4M2" +
            "AHhK7GVJVzCEZYuTUsCx1hqy5qgVapSkHAO/nfHddd+dhOngwYNBFOUkADg1SZ0ZGd97764IzMK+fOKzj7z0xuvCyq1sWW3EiBaC" +
            "AHumk5MErIUdA2Fsw1eRRMxvMuQzEROzZeBdyVSFIGmtcs7xCnzWlCQwLIikYaFABvV63X6yFplVpJSAZWMv4CaTMgDL9/S2NkhK" +
            "399DlAhig8aaWcg/6QRW9iN6zUf/1u/8KKOI2Ww0mRoYQVIYa5XkUgFEuyxZAxCsBdMGqFiCBQQ5Anh0W2HLH3Q6i/L66zcN3rHX" +
            "MTU189Vh3st6zDcRKWFghLW8A5bKRFaB2ZMqu3hg+vQrgkhoG2+TUhghpDUwBQeiZ2AVSbrKWLAg0WWlYK0lOuehyRYCkG5DvXs0" +
            "GeXG8kjgA8BgaByx2W0AiIjI7D9y5EAtdvNGOR1jEqnZaLKS3i1ZyAATWf3O+HsDL969eCDkWxfLGBAJVoCAgRWQDLLCMdlNewC8" +
            "8EkoRHwZsI+R+wLipGAdcdkFz+t9AAsbq0nJWYC3v/+Uwga8KIJnrBX4PksqWYCEfSsMIpLfdfz6fRXP/R5A9oZDwuc8nIRiAqnE" +
            "WKtgB8QsQcwbA450TsaGtQSVZwbL6u69E+etyOzbty38xpHZFIfiNsBKAWYWZMDGbmSLuA9iD4RrmE0MIJSKDCw0IKzhM1/GbIgA" +
            "EDKw4lolyJ7L70pEZJjes+V+3+5tyxf63Zn8TP3bh06mBgALSIYA2/fKvH+I+RQG+FzwIfE2P5IYYBYkYWjbGXD5/nstG7mf01Mv" +
            "NNs2WbtMiA+/HEkKZY2uggRveIjvkVhkWECe6fGnSSGEw58AwGXx1p37fo4pvTOn9EnRgyFmayydU80zgIBUvmHWkjWIGW8TnOKz" +
            "/2grsM3Gw00A3rjQF3hKCks8ZFgB4C3tKrsBGpZZk+CIQUzWalg2IKvp/NUCBrE+34YnfESZT98HwsEn4+YI+4mrdOq4L/HhEx50" +
            "dgGRkFlcbH77rt2LD7JC7MfgrVzIIzs3AlCx51vXJOGGFvs52WA660ywIEZDuME8mOnAyytVm0RSRCFVUrnW1VeP9Z987bWsDs2P" +
            "bjBDcExEhpnfzDwzCQvBCYhjYdnwBvR84AVnrSUQhW6+9l1tRmaWBw6dzDGYCRdThh/51mBEguCeCXQ+JLCIP9Fg8vEBi/nIAeZN" +
            "cAkssyHW33k3+aybrATw+kAvMKOGx80wIBZSeAE1OewDQKctyU3RtDS2z0LkrNVVgpy3wGADyEzCsIKZqxv6RIL5Q5yVFALWWttt" +
            "LH5XK++hp+by0uObCKxxsR7xkTtiYJ61jO1C/IlCiO9JvuXT4LFcyJSxzFbaiPn8C4GAhEHpH92792wMceqdrzkjyvUSgJemp6ed" +
            "hioU21dtbdxHb/VH/Nr0tLNdlXdLmOs/rE6OZbaWOZuW+osHXjhxigmtD/M50nCWhWBrLypqXLRPsD/z3TgVH+PSvhBg/j8XQD4k" +
            "k4doCQAAAABJRU5ErkJggg==";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        showHomeScreen();
    }

    private void setupLayout() {
        ScrollView scroll = new ScrollView(this);
        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(28, 24, 28, 28);
        layout.setBackgroundColor(Color.rgb(248, 250, 255));
        scroll.addView(layout);
        setContentView(scroll);
    }

private void addText(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setPadding(4, 10, 4, 10);
        layout.addView(t);
    }

    private EditText addInput(String hint, int type) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setTextSize(16);
        e.setSingleLine(true);
        e.setInputType(type);
        e.setPadding(12, 8, 12, 8);
        layout.addView(e);
        return e;
    }

    private void addButton(String title, Runnable action) {
        Button b = new Button(this);
        b.setText(title);
        b.setAllCaps(false);
        b.setTextSize(16);
        b.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        p.setMargins(0, 7, 0, 7);
        layout.addView(b, p);
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private String text(EditText e) {
        return e.getText().toString().trim();
    }

    private void showHomeScreen() {
        setupLayout();
        addText("IHRAO - महाराष्ट्र", 28, Color.BLUE);
        addText("Indian Human Rights Association", 16, Color.DKGRAY);
        addButton("सदस्य नोंदणी / Member Registration", this::showRegistration);
        addButton("सदस्य Login", this::showMemberLogin);
        addButton("Admin Login", this::showAdminLogin);
        addButton("Office Bearers", this::showOfficeBearers);
        addButton("भाषा / Language", this::showLanguage);
    }

    private void showLanguage() {
        setupLayout();
        addText("Select Language", 24, Color.BLUE);
        addButton("मराठी", () -> { selectedLanguage = "mr"; showHomeScreen(); });
        addButton("हिंदी", () -> { selectedLanguage = "hi"; showHomeScreen(); });
        addButton("English", () -> { selectedLanguage = "en"; showHomeScreen(); });
        addButton("Back", this::showHomeScreen);
    }

private void showRegistration() {
        setupLayout();
        addText("IHRAO MEMBER REGISTRATION", 23, Color.BLUE);
        EditText name = addInput("पूर्ण नाव / Full Name", InputType.TYPE_CLASS_TEXT);
        EditText phone = addInput("मोबाईल नंबर", InputType.TYPE_CLASS_PHONE);
        EditText email = addInput("Email", InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        EditText address = addInput("पूर्ण पत्ता", InputType.TYPE_CLASS_TEXT);
        EditText password = addInput("Password (किमान 6 अक्षरे)", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        addButton("Register", () -> {
            String n = text(name), ph = text(phone), em = text(email), ad = text(address), pw = text(password);
            if (n.isEmpty() || ph.isEmpty() || em.isEmpty() || ad.isEmpty() || pw.length() < 6) {
                toast("सर्व माहिती भरा. Password किमान 6 अक्षरांचा असावा.");
                return;
            }
            auth.createUserWithEmailAndPassword(em, pw).addOnSuccessListener(result -> {
                FirebaseUser user = result.getUser();
                if (user == null) { toast("Registration failed"); return; }
                Map<String, Object> data = new HashMap<>();
                data.put("uid", user.getUid());
                data.put("name", n);
                data.put("phone", ph);
                data.put("email", em);
                data.put("address", ad);
                data.put("status", "pending");
                data.put("createdAt", FieldValue.serverTimestamp());
                data.put("memberId", "");
                db.collection("Members").document(user.getUid()).set(data)
                        .addOnSuccessListener(v -> {
                            toast("नोंदणी यशस्वी. Admin मंजुरीची प्रतीक्षा करा.");
                            showHomeScreen();
                        })
                        .addOnFailureListener(e -> toast("Firestore Error: " + e.getMessage()));
            }).addOnFailureListener(e -> toast("Registration Error: " + e.getMessage()));
        });
        addButton("Back", this::showHomeScreen);
    }

private void showMemberLogin() {
        setupLayout();
        addText("MEMBER LOGIN", 24, Color.BLUE);
        EditText email = addInput("Email", InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        EditText password = addInput("Password", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        addButton("Login", () -> login(email, password, false));
        addButton("Back", this::showHomeScreen);
    }

    private void showAdminLogin() {
        setupLayout();
        addText("IHRAO ADMIN LOGIN", 24, Color.BLUE);
        EditText email = addInput("Admin Email", InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        EditText password = addInput("Password", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        addButton("Admin Login", () -> login(email, password, true));
        addButton("Back", this::showHomeScreen);
    }

    private void login(EditText email, EditText password, boolean admin) {
        String em = text(email), pw = text(password);
        if (em.isEmpty() || pw.isEmpty()) { toast("Email आणि Password भरा"); return; }
        auth.signInWithEmailAndPassword(em, pw).addOnSuccessListener(result -> {
            FirebaseUser user = result.getUser();
            if (user == null) { toast("Login failed"); return; }
            if (admin) {
                db.collection("Admins").document(user.getUid()).get()
                        .addOnSuccessListener(doc -> {
                            String role = doc.getString("role");
                            if ("super_admin".equals(role) || "admin".equals(role)) {
                                currentRole = role;
                                showAdminDashboard();
                            } else {
                                auth.signOut();
                                toast("या खात्याला Admin परवानगी नाही.");
                            }
                        }).addOnFailureListener(e -> toast("Admin तपासणी अयशस्वी: " + e.getMessage()));
            } else {
                db.collection("Members").document(user.getUid()).get()
                        .addOnSuccessListener(doc -> {
                            if (!doc.exists()) { toast("Member record सापडला नाही."); return; }
                            if ("approved".equals(doc.getString("status"))) showMemberProfile(doc);
                            else toast("तुमचे खाते अजून मंजूर झालेले नाही.");
                        }).addOnFailureListener(e -> toast("Login Error: " + e.getMessage()));
            }
        }).addOnFailureListener(e -> toast("Login Error: " + e.getMessage()));
    }

private void showMemberProfile(DocumentSnapshot doc) {
        setupLayout();
        addText("IHRAO MEMBER PROFILE", 24, Color.BLUE);
        addText("Name: " + safe(doc, "name"), 18, Color.BLACK);
        addText("Mobile: " + safe(doc, "phone"), 18, Color.BLACK);
        addText("Email: " + safe(doc, "email"), 18, Color.BLACK);
        addText("Address: " + safe(doc, "address"), 18, Color.BLACK);
        addText("Member ID: " + safe(doc, "memberId"), 20, Color.rgb(0, 100, 0));
        addText("Designation: " + safe(doc, "designation"), 17, Color.BLACK);
        addText("District: " + safe(doc, "district"), 17, Color.BLACK);
        String photo = doc.getString("photoUrl");
        if (photo != null && !photo.isEmpty()) addText("Profile Photo URL: " + photo, 12, Color.DKGRAY);
        addButton("Update Profile", this::showUpdateProfile);
        addButton("Membership Details", this::showMembershipDetails);
        addButton("Notifications", this::showNotifications);
        addButton("Upload / Change Photo", () -> {
            Intent pick = new Intent(Intent.ACTION_GET_CONTENT);
            pick.setType("image/*");
            startActivityForResult(Intent.createChooser(pick, "Select Photo"), PICK_IMAGE);
        });
        addButton("Digital ID Card + QR", () -> showDigitalId(doc));
        addButton("Submit Complaint", this::showComplaintForm);
        addButton("My Appointment Letters", () -> showMyLetters(doc.getId()));
        addButton("Logout", () -> { auth.signOut(); showHomeScreen(); });
    }

    private String safe(DocumentSnapshot doc, String key) {
        String value = doc.getString(key);
        return value == null ? "" : value;
    }

private void showDigitalId(DocumentSnapshot doc) {
        setupLayout();
        addText("IHRAO DIGITAL ID CARD", 24, Color.BLUE);
        addText("INDIAN HUMAN RIGHTS ASSOCIATION", 14, Color.DKGRAY);
        addText("Name: " + safe(doc, "name"), 18, Color.BLACK);
        addText("Member ID: " + safe(doc, "memberId"), 20, Color.rgb(0, 100, 0));
        addText("Designation: " + safe(doc, "designation"), 16, Color.BLACK);
        addText("District: " + safe(doc, "district"), 16, Color.BLACK);
        ImageView qrView = new ImageView(this);
        try {
            String id = safe(doc, "memberId");
            if (!id.isEmpty()) {
                BitMatrix matrix = new QRCodeWriter().encode(id, BarcodeFormat.QR_CODE, 500, 500);
                Bitmap bitmap = Bitmap.createBitmap(500, 500, Bitmap.Config.ARGB_8888);
                for (int x = 0; x < 500; x++) {
                    for (int y = 0; y < 500; y++) bitmap.setPixel(x, y, matrix.get(x, y) ? Color.BLACK : Color.WHITE);
                }
                qrView.setImageBitmap(bitmap);
                qrView.setAdjustViewBounds(true);
                layout.addView(qrView);
            }
        } catch (WriterException e) {
            toast("QR तयार करता आला नाही: " + e.getMessage());
        }
        addText("टीप: QR मध्ये फक्त Member ID आहे. अधिकृत पडताळणीसाठी स्वतंत्र verification व्यवस्था आवश्यक आहे.", 13, Color.DKGRAY);
        addButton("Back to Profile", () -> reloadMemberProfile());
    }

 private void reloadMemberProfile() {
        if (auth.getCurrentUser() == null) { showHomeScreen(); return; }
        db.collection("Members").document(auth.getCurrentUser().getUid()).get()
                .addOnSuccessListener(this::showMemberProfile)
                .addOnFailureListener(e -> toast(e.getMessage()));
    }

    private void showAdminDashboard() {
        setupLayout();
        addText("IHRAO ADMIN DASHBOARD", 24, Color.BLUE);
        addButton("All Members / Pending Approval", this::showMembers);
        addButton("Office Bearers Management", this::showBearersAdmin);
        addButton("View Complaints", this::showAllComplaints);
        addButton("Issue Appointment Letter", this::showIssueLetter);
        addButton("Send Notification to Members", this::showAdminNotificationScreen);
        addButton("Logout", () -> { auth.signOut(); currentRole = "member"; showHomeScreen(); });
    }

    private void showMembers() {
        setupLayout();
        addText("MEMBER MANAGEMENT", 23, Color.BLUE);
        if (!"super_admin".equals(currentRole)) {
            addText("Members list फक्त Super Admin साठी उपलब्ध आहे.", 16, Color.RED);
            addButton("Back", this::showAdminDashboard);
            return;
        }
        db.collection("Members").get().addOnSuccessListener(snapshot -> {
            for (DocumentSnapshot d : snapshot.getDocuments()) {
                addText(safe(d, "name") + " | " + safe(d, "phone") + " | " + safe(d, "status"), 16, Color.BLACK);
                if ("pending".equals(d.getString("status"))) {
                    addButton("Approve: " + safe(d, "name"), () -> showApprovalDialog(d));
                    addButton("Reject: " + safe(d, "name"), () -> rejectMember(d.getId()));
                }
            }
        }).addOnFailureListener(e -> toast("Members Error: " + e.getMessage()));
        addButton("Back", this::showAdminDashboard);
    }

    private void showApprovalDialog(DocumentSnapshot memberDoc) {
        LinearLayout box = new LinearLayout(this);
        box.setPadding(30, 20, 30, 10);
        box.setOrientation(LinearLayout.VERTICAL);
        EditText designation = new EditText(this);
        designation.setHint("Designation");
        EditText district = new EditText(this);
        district.setHint("District");
        box.addView(designation);
        box.addView(district);
        new android.app.AlertDialog.Builder(this)
                .setTitle("Approve Member")
                .setView(box)
                .setPositiveButton("Approve", (dialog, which) ->
                        approveMember(memberDoc.getId(), text(designation), text(district)))
                .setNegativeButton("Cancel", null).show();
    }
  
  private void approveMember(String uid, String designation, String district) {
        if (designation.isEmpty() || district.isEmpty()) { toast("Designation आणि District भरा."); return; }
        com.google.firebase.firestore.DocumentReference member = db.collection("Members").document(uid);
        com.google.firebase.firestore.DocumentReference counter = db.collection("Counters").document("memberId");
        db.runTransaction(transaction -> {
            DocumentSnapshot counterDoc = transaction.get(counter);
            DocumentSnapshot memberDoc = transaction.get(member);
            if (!counterDoc.exists()) throw new IllegalStateException("Counters/memberId मध्ये lastNumber: 0 तयार करा.");
            if (!memberDoc.exists() || !"pending".equals(memberDoc.getString("status")))
                throw new IllegalStateException("Member pending स्थितीत नाही.");
            Long last = counterDoc.getLong("lastNumber");
            if (last == null) throw new IllegalStateException("Counter lastNumber चुकीचा आहे.");
            long next = last + 1;
            String memberId = String.format(java.util.Locale.US, "IHRAO-MH-%04d", next);
            Map<String, Object> counterUpdate = new HashMap<>();
            counterUpdate.put("lastNumber", next);
            transaction.update(counter, counterUpdate);
            Map<String, Object> updates = new HashMap<>();
            updates.put("status", "approved");
            updates.put("memberId", memberId);
            updates.put("approvedAt", FieldValue.serverTimestamp());
            updates.put("designation", designation);
            updates.put("district", district);
            transaction.update(member, updates);
            return memberId;
        }).addOnSuccessListener(id -> { toast("Approved! Member ID: " + id); showMembers(); })
          .addOnFailureListener(e -> toast("Approval Failed: " + e.getMessage()));
    }

private void rejectMember(String uid) {
        db.collection("Members").document(uid).update("status", "rejected")
                .addOnSuccessListener(v -> { toast("Member rejected"); showMembers(); })
                .addOnFailureListener(e -> toast("Reject Error: " + e.getMessage()));
    }

    private void showOfficeBearers() {
        setupLayout();
        addText("IHRAO OFFICE BEARERS", 23, Color.BLUE);
        db.collection("OfficeBearers").get().addOnSuccessListener(snapshot -> {
            if (snapshot.isEmpty()) addText("सध्या माहिती उपलब्ध नाही.", 16, Color.DKGRAY);
            for (DocumentSnapshot d : snapshot.getDocuments()) {
                addText(safe(d, "name") + "\n" + safe(d, "designation") + "\n" + safe(d, "district") + "\n" + safe(d, "phone"), 17, Color.BLACK);
            }
        }).addOnFailureListener(e -> toast("Office Bearers: Firestore Rules तपासा. " + e.getMessage()));
        addButton("Back", this::showHomeScreen);
    }

private void showBearersAdmin() {
        setupLayout();
        addText("OFFICE BEARERS MANAGEMENT", 22, Color.BLUE);
        EditText name = addInput("Name", InputType.TYPE_CLASS_TEXT);
        EditText designation = addInput("Designation", InputType.TYPE_CLASS_TEXT);
        EditText district = addInput("District", InputType.TYPE_CLASS_TEXT);
        EditText phone = addInput("Phone", InputType.TYPE_CLASS_PHONE);
        addButton("Add Office Bearer", () -> {
            Map<String, Object> data = new HashMap<>();
            data.put("name", text(name));
            data.put("designation", text(designation));
            data.put("district", text(district));
            data.put("phone", text(phone));
            if (text(name).isEmpty() || text(designation).isEmpty()) { toast("Name आणि Designation आवश्यक."); return; }
            db.collection("OfficeBearers").add(data)
                    .addOnSuccessListener(r -> toast("Office Bearer added"))
                    .addOnFailureListener(e -> toast("Add failed: " + e.getMessage()));
        });
        addButton("View Office Bearers", this::showOfficeBearers);
        addButton("Back", this::showAdminDashboard);
    }

private void showComplaintForm() {
        setupLayout();
        addText("SUBMIT COMPLAINT", 23, Color.BLUE);
        EditText subject = addInput("Complaint Subject", InputType.TYPE_CLASS_TEXT);
        EditText details = new EditText(this);
        details.setHint("Complaint Details");
        details.setMinLines(4);
        details.setGravity(Gravity.TOP);
        layout.addView(details);
        addButton("Submit", () -> {
            if (auth.getCurrentUser() == null) { toast("Login करा."); return; }
            Map<String, Object> data = new HashMap<>();
            data.put("uid", auth.getCurrentUser().getUid());
            data.put("subject", text(subject));
            data.put("details", details.getText().toString().trim());
            data.put("status", "submitted");
            data.put("createdAt", FieldValue.serverTimestamp());
            db.collection("Complaints").add(data)
                    .addOnSuccessListener(r -> { toast("Complaint submitted"); reloadMemberProfile(); })
                    .addOnFailureListener(e -> toast("Complaint failed: " + e.getMessage()));
        });
        addButton("Back", this::reloadMemberProfile);
    }

    private void showAllComplaints() {
        setupLayout();
        addText("ALL COMPLAINTS", 23, Color.BLUE);
        db.collection("Complaints").get().addOnSuccessListener(snapshot -> {
            for (DocumentSnapshot d : snapshot.getDocuments()) {
                addText("Subject: " + safe(d, "subject") + "\nDetails: " + safe(d, "details") +
                        "\nStatus: " + safe(d, "status") + "\nMember UID: " + safe(d, "uid"), 16, Color.BLACK);
            }
        }).addOnFailureListener(e -> toast("Complaints access: Rules तपासा. " + e.getMessage()));
        addButton("Back", this::showAdminDashboard);
    }

 private void showIssueLetter() {
        setupLayout();
        addText("ISSUE APPOINTMENT LETTER", 22, Color.BLUE);
        addText("नियुक्ती पत्रासाठी Approved Member निवडा", 16, Color.DKGRAY);
        Spinner memberSpinner = new Spinner(this);
        ArrayList<DocumentSnapshot> approvedMembers = new ArrayList<>();
        ArrayAdapter<String> memberAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, new ArrayList<>());
        memberAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        memberSpinner.setAdapter(memberAdapter);
        layout.addView(memberSpinner);
        db.collection("Members").whereEqualTo("status", "approved").get()
                .addOnSuccessListener(members -> {
                    approvedMembers.clear();
                    memberAdapter.clear();
                    for (DocumentSnapshot member : members.getDocuments()) {
                        approvedMembers.add(member);
                        memberAdapter.add(safe(member, "name") + " | " + safe(member, "memberId")
                                + " | " + safe(member, "district"));
                    }
                    memberAdapter.notifyDataSetChanged();
                    if (approvedMembers.isEmpty()) toast("Approved Member उपलब्ध नाहीत.");
                })
                .addOnFailureListener(e -> toast("Members load failed: " + e.getMessage()));

        EditText title = addInput("Letter / Appointment Title", InputType.TYPE_CLASS_TEXT);
        EditText body = new EditText(this);
        body.setHint("Letter मजकूर");
        body.setMinLines(6);
        body.setGravity(Gravity.TOP);
        body.setTextSize(16);
        layout.addView(body);

    addButton("Issue Letter", () -> {
            String letterTitle = text(title);
            String letterBody = body.getText().toString().trim();
            int selected = memberSpinner.getSelectedItemPosition();
            if (approvedMembers.isEmpty() || selected < 0 || selected >= approvedMembers.size()
                    || letterTitle.isEmpty() || letterBody.isEmpty()) {
                toast("Member निवडा आणि Title व Letter मजकूर भरा.");
                return;
            }
            if (auth.getCurrentUser() == null) {
                toast("Admin login आवश्यक आहे.");
                return;
            }

            DocumentSnapshot member = approvedMembers.get(selected);
            String memberUid = member.getId();
            if (!"approved".equals(member.getString("status"))) {
                toast("फक्त Approved Member साठी पत्र देता येईल.");
                return;
            }

                        Map<String, Object> data = new HashMap<>();
                        data.put("memberUid", memberUid);
                        data.put("memberName", safe(member, "name"));
                        data.put("memberId", safe(member, "memberId"));
                        data.put("designation", safe(member, "designation"));
                        data.put("district", safe(member, "district"));
                        data.put("title", letterTitle);
                        data.put("body", letterBody);
                        data.put("createdAt", FieldValue.serverTimestamp());
                        data.put("letterDate", new java.text.SimpleDateFormat(
                                "dd-MM-yyyy", java.util.Locale.getDefault()).format(new java.util.Date()));
                        data.put("issuedBy", auth.getCurrentUser().getUid());

            db.collection("AppointmentLetters").add(data)
                    .addOnSuccessListener(ref -> {
                        toast("Appointment Letter यशस्वीरित्या जारी झाले.");
                        showAdminDashboard();
                    })
                    .addOnFailureListener(e -> toast("Letter failed: " + e.getMessage()));
        });
        addButton("Back", this::showAdminDashboard);
    }

    private void showMyLetters(String uid) {
        setupLayout();
        addText("MY APPOINTMENT LETTERS", 22, Color.BLUE);
        TextView loading = new TextView(this);
        loading.setText("पत्रे लोड होत आहेत...");
        loading.setTextSize(16);
        layout.addView(loading);

    db.collection("AppointmentLetters").whereEqualTo("memberUid", uid).get()
                .addOnSuccessListener(snapshot -> {
                    layout.removeView(loading);
                    if (snapshot.isEmpty()) {
                        addText("अजून Appointment Letter उपलब्ध नाही.", 16, Color.DKGRAY);
                    }
                    for (DocumentSnapshot d : snapshot.getDocuments()) {
                        LinearLayout card = new LinearLayout(this);
                        card.setOrientation(LinearLayout.VERTICAL);
                        card.setPadding(16, 12, 16, 12);
                        card.setBackgroundColor(Color.rgb(235, 240, 250));

                        TextView heading = new TextView(this);
                        heading.setText(safe(d, "title"));
                        heading.setTextSize(18);
                        heading.setTextColor(Color.BLACK);

                        TextView details = new TextView(this);
                        details.setText("पद: " + safe(d, "designation")
                                + "\nजिल्हा: " + safe(d, "district")
                                + "\nदिनांक: " + safe(d, "letterDate"));
                        details.setTextSize(15);
                        details.setTextColor(Color.DKGRAY);

                        card.addView(heading);
                        card.addView(details);
                        layout.addView(card);
                        addButton("VIEW / DOWNLOAD PDF", () -> createAndSaveLetterPdf(d));
                    }
                })
                .addOnFailureListener(e -> {
                    loading.setText("Letters load failed: " + e.getMessage());
                    toast("Letters access: Firestore Rules तपासा. " + e.getMessage());
                });
        addButton("Back", this::reloadMemberProfile);
    }

    private void createAndSaveLetterPdf(DocumentSnapshot letter) {
        try {
            pendingLetterPdf = buildAppointmentPdf(letter);
            String safeTitle = safe(letter, "title").replaceAll("[^a-zA-Z0-9_-]", "_");
            if (safeTitle.isEmpty()) safeTitle = "Appointment_Letter";
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("application/pdf");
            intent.putExtra(Intent.EXTRA_TITLE, safeTitle + ".pdf");
            startActivityForResult(intent, CREATE_LETTER_PDF);
        } catch (Exception e) {
            pendingLetterPdf = null;
            toast("PDF तयार करता आला नाही: " + e.getMessage());
        }
    }

private Bitmap decodeEmbeddedImage(String base64) {
        try {
            byte[] bytes = Base64.decode(base64, Base64.DEFAULT);
            return android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
        } catch (Exception e) {
            return null;
        }
    }

    private byte[] buildAppointmentPdf(DocumentSnapshot letter) throws Exception {
        PdfDocument pdf = new PdfDocument();
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        linePaint.setStrokeWidth(1.5f);
        linePaint.setColor(Color.rgb(30, 90, 160));

        final int pageWidth = 595;
        final int pageHeight = 842;
        final int margin = 42;
        PdfDocument.Page page = pdf.startPage(
                new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create());
        Canvas canvas = page.getCanvas();

        // Organisation logo
        Bitmap logo = decodeEmbeddedImage(IHRAO_LOGO_BASE64);
        if (logo != null) {
            android.graphics.Rect logoRect = new android.graphics.Rect(250, 22, 345, 117);
            canvas.drawBitmap(logo, null, logoRect, paint);
            logo.recycle();
        }

        int y = 137;
        paint.setColor(Color.rgb(0, 91, 170));
        paint.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        paint.setTextSize(16);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("INTERNATIONAL HUMAN RIGHTS", pageWidth / 2f, y, paint);
        y += 21;
        canvas.drawText("AMBASSADORS ORGANISATION", pageWidth / 2f, y, paint);
        y += 18;

        paint.setColor(Color.DKGRAY);
        paint.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        paint.setTextSize(9);
        canvas.drawText("Ministry of Corporate Affairs, Government of India", pageWidth / 2f, y, paint);
        paint.setTextAlign(Paint.Align.LEFT);
        y += 16;
        canvas.drawLine(margin, y, pageWidth - margin, y, linePaint);
        y += 32;

        paint.setColor(Color.BLACK);
        paint.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        paint.setTextSize(19);
        canvas.drawText("APPOINTMENT LETTER", margin, y, paint);
        y += 34;

        paint.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        paint.setTextSize(12);
        y = drawPdfWrapped(canvas, "Date: " + safe(letter, "letterDate"), margin, y, paint, pageWidth - 2 * margin);
        y += 8;
        y = drawPdfWrapped(canvas, "To, " + safe(letter, "memberName"), margin, y, paint, pageWidth - 2 * margin);
        y = drawPdfWrapped(canvas, "Member ID: " + safe(letter, "memberId"), margin, y, paint, pageWidth - 2 * margin);
        y = drawPdfWrapped(canvas, "Designation: " + safe(letter, "designation"), margin, y, paint, pageWidth - 2 * margin);
        y = drawPdfWrapped(canvas, "District: " + safe(letter, "district"), margin, y, paint, pageWidth - 2 * margin);
        y += 18;

        paint.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        paint.setTextSize(15);
        y = drawPdfWrapped(canvas, safe(letter, "title"), margin, y, paint, pageWidth - 2 * margin);
        y += 12;

        paint.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        paint.setTextSize(12);
        y = drawPdfWrapped(canvas, safe(letter, "body"), margin, y, paint, pageWidth - 2 * margin);

        // Authorised signatory block
        int signY = Math.max(y + 22, 650);
        signY = Math.min(signY, 690);
        int signX = pageWidth - margin - 165;
        Bitmap signature = BitmapFactory.decodeResource(
        getResources(),
        R.drawable.sachinsign
);
        if (signature != null) {
            android.graphics.Rect signatureRect =
                    new android.graphics.Rect(signX + 5, signY, signX + 145, signY + 65);
            canvas.drawBitmap(signature, null, signatureRect, paint);
            signature.recycle();
        }

    paint.setColor(Color.BLACK);
        paint.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        paint.setTextSize(11);
        canvas.drawText("Sachin Haribhau Magar", signX, signY + 78, paint);
        paint.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        paint.setTextSize(10);
        canvas.drawText("National President", signX, signY + 94, paint);
        canvas.drawText("IHRAO", signX, signY + 108, paint);

        canvas.drawLine(margin, pageHeight - 55, pageWidth - margin, pageHeight - 55, linePaint);
        paint.setTextSize(8);
        paint.setColor(Color.GRAY);
        canvas.drawText("Electronically generated by the IHRAO application.", margin, pageHeight - 35, paint);

        pdf.finishPage(page);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        pdf.writeTo(output);
        pdf.close();
        return output.toByteArray();
    }

    private int drawPdfWrapped(Canvas canvas, String value, int x, int y, Paint paint, int maxWidth) {
        if (value == null || value.trim().isEmpty()) return y + 20;
        String[] paragraphs = value.split("\\n");
        for (String paragraph : paragraphs) {
            String remaining = paragraph;
            if (remaining.isEmpty()) {
                y += 18;
                continue;
            }
            while (!remaining.isEmpty()) {
                int count = remaining.length();
                while (count > 1 && paint.measureText(remaining.substring(0, count)) > maxWidth) count--;
                canvas.drawText(remaining.substring(0, count), x, y, paint);
                y += 20;
                remaining = remaining.substring(count).trim();
                if (y > 745) break;
            }
        }
        return y;
    }

// MEMBER: UPDATE PROFILE
    private void showUpdateProfile() {
        if (auth.getCurrentUser() == null) {
            toast("Login करा.");
            showHomeScreen();
            return;
             }

        setupLayout();
        addText("UPDATE MEMBER PROFILE", 23, Color.BLUE);
        String uid = auth.getCurrentUser().getUid();
        EditText name = addInput("Full Name", InputType.TYPE_CLASS_TEXT);
        EditText phone = addInput("Mobile Number", InputType.TYPE_CLASS_PHONE);
        EditText address = addInput("Address", InputType.TYPE_CLASS_TEXT);

        db.collection("Members").document(uid).get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        name.setText(safe(doc, "name"));
                        phone.setText(safe(doc, "phone"));
                        address.setText(safe(doc, "address"));
                    }
                })
                .addOnFailureListener(e -> toast("Profile load failed: " + e.getMessage()));

        addButton("Save Changes", () -> {
            if (text(name).isEmpty() || text(phone).isEmpty() || text(address).isEmpty()) {
                toast("सर्व माहिती भरा.");
                return;
            }
            Map<String, Object> updates = new HashMap<>();
            updates.put("name", text(name));
            updates.put("phone", text(phone));
            updates.put("address", text(address));
            db.collection("Members").document(uid).update(updates)
                    .addOnSuccessListener(v -> {
                        toast("Profile updated");
                        reloadMemberProfile();
                    })
                    .addOnFailureListener(e -> toast("Update failed: " + e.getMessage()));
        });
        addButton("Back", this::reloadMemberProfile);
    }

    // MEMBER: MEMBERSHIP DETAILS
    private void showMembershipDetails() {
        if (auth.getCurrentUser() == null) {
            toast("Login करा.");
            showHomeScreen();
            return;
        }
        setupLayout();
        addText("MEMBERSHIP DETAILS", 23, Color.BLUE);
        String uid = auth.getCurrentUser().getUid();
        TextView info = new TextView(this);
        info.setText("Loading membership details...");
        info.setTextSize(17);
        info.setTextColor(Color.BLACK);
        info.setPadding(8, 18, 8, 18);
        layout.addView(info);

        db.collection("Members").document(uid).get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists()) {
                        info.setText("Membership record not found.");
                        return;
                    }
                    String details = "Name: " + safe(doc, "name")
                            + "\n\nMember ID: " + safe(doc, "memberId")
                            + "\n\nMembership Status: " + safe(doc, "status")
                            + "\n\nDesignation: " + safe(doc, "designation")
                            + "\n\nDistrict: " + safe(doc, "district")
                            + "\n\nJoining Date: " + safe(doc, "joiningDate");
                    info.setText(details);
                })
                .addOnFailureListener(e -> info.setText("Error: " + e.getMessage()));
        addButton("Back", this::reloadMemberProfile);
    }

    // MEMBER: READ PERSONAL NOTIFICATIONS
    private void showNotifications() {
        if (auth.getCurrentUser() == null) {
            toast("Login करा.");
            showHomeScreen();
            return;
        }
         setupLayout();
        addText("IHRAO NOTIFICATIONS", 23, Color.BLUE);
        String uid = auth.getCurrentUser().getUid();
        TextView loading = new TextView(this);
        loading.setText("Loading notifications...");
        loading.setTextSize(16);
        layout.addView(loading);

  db.collection("Members").document(uid).collection("Notifications")
                .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(snapshot -> {
                    layout.removeView(loading);
                    if (snapshot.isEmpty()) {
                        addText("सध्या कोणतीही सूचना नाही.", 17, Color.DKGRAY);
                        return;
                    }
                    for (DocumentSnapshot d : snapshot.getDocuments()) {
                        LinearLayout card = new LinearLayout(this);
                        card.setOrientation(LinearLayout.VERTICAL);
                        card.setPadding(18, 14, 18, 14);
                        card.setBackgroundColor(Color.rgb(235, 240, 250));
                        TextView heading = new TextView(this);
                        heading.setText(safe(d, "title"));
                        heading.setTextSize(18);
                        heading.setTextColor(Color.BLACK);
                        TextView body = new TextView(this);
                        body.setText(safe(d, "message"));
                        body.setTextSize(16);
                        body.setTextColor(Color.DKGRAY);
                        TextView date = new TextView(this);
                        date.setText(safe(d, "date"));
                        date.setTextSize(12);
                        date.setTextColor(Color.GRAY);
                        card.addView(heading);
                        card.addView(body);
                        card.addView(date);
                        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT);
                        params.setMargins(0, 8, 0, 8);
                        layout.addView(card, params);
                    }
                })
                .addOnFailureListener(e -> loading.setText("Notifications load failed: " + e.getMessage()));
        addButton("Back", this::reloadMemberProfile);
    }

 // ADMIN: SEND NOTIFICATION TO ALL MEMBERS
    private void showAdminNotificationScreen() {
        if (auth.getCurrentUser() == null) {
            toast("Admin login आवश्यक आहे.");
            showHomeScreen();
            return;
        }
        setupLayout();
        addText("SEND NOTIFICATION", 23, Color.BLUE);
        EditText title = addInput("Notification Title", InputType.TYPE_CLASS_TEXT);
        EditText message = new EditText(this);
        message.setHint("Notification Message");
        message.setMinLines(4);
        message.setGravity(Gravity.TOP);
        layout.addView(message);

        addButton("Send to All Members", () -> {
            String t = text(title);
            String m = message.getText().toString().trim();
            if (t.isEmpty() || m.isEmpty()) {
                toast("Title आणि Message भरा.");
                return;
            }
            String adminUid = auth.getCurrentUser().getUid();
            db.collection("Admins").document(adminUid).get()
                    .addOnSuccessListener(adminDoc -> {
                        String role = adminDoc.getString("role");
                        if (!"admin".equals(role) && !"super_admin".equals(role)) {
                            toast("Admin permission नाही.");
                            return;
                        }
                        db.collection("Members").get()
                                .addOnSuccessListener(members -> {
                                    if (members.isEmpty()) {
                                        toast("Members उपलब्ध नाहीत.");
                                        return;
                                    }
                                    String date = new java.text.SimpleDateFormat(
                                            "dd-MM-yyyy HH:mm", java.util.Locale.getDefault())
                                            .format(new java.util.Date());
                                    sendNotificationBatches(members.getDocuments(), t, m, date, 0);
                                })
                                .addOnFailureListener(e -> toast("Members load failed: " + e.getMessage()));
                    })
                    .addOnFailureListener(e -> toast("Admin verification failed: " + e.getMessage()));
        });
        addButton("Back", this::showAdminDashboard);
    }

 private void sendNotificationBatches(java.util.List<DocumentSnapshot> members,
                                         String title, String message, String date, int startIndex) {
        if (startIndex >= members.size()) {
            toast("सर्व सदस्यांना सूचना पाठवली.");
            showAdminDashboard();
            return;
        }
        com.google.firebase.firestore.WriteBatch batch = db.batch();
        int endIndex = Math.min(startIndex + 450, members.size());
        for (int i = startIndex; i < endIndex; i++) {
            DocumentSnapshot member = members.get(i);
            Map<String, Object> notification = new HashMap<>();
            notification.put("title", title);
            notification.put("message", message);
            notification.put("date", date);
            notification.put("createdAt", FieldValue.serverTimestamp());
            notification.put("read", false);
            batch.set(db.collection("Members").document(member.getId())
                    .collection("Notifications").document(), notification);
        }
        batch.commit()
                .addOnSuccessListener(v -> sendNotificationBatches(members, title, message, date, endIndex))
                .addOnFailureListener(e -> toast("Notification send failed: " + e.getMessage()));
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri uri = data.getData();
            uploadPhoto(uri);
            return;
        }

    if (requestCode == CREATE_LETTER_PDF) {
            if (resultCode == RESULT_OK && data != null && data.getData() != null && pendingLetterPdf != null) {
                Uri uri = data.getData();
                try {
                    try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                        if (out == null) throw new Exception("PDF file उघडता आली नाही.");
                        out.write(pendingLetterPdf);
                        out.flush();
                    }
                    toast("PDF सेव्ह झाली.");
                    Intent viewIntent = new Intent(Intent.ACTION_VIEW);
                    viewIntent.setDataAndType(uri, "application/pdf");
                    viewIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    try {
                        startActivity(viewIntent);
                    } catch (Exception noViewer) {
                        toast("PDF सेव्ह झाली. ती Files app मधून उघडा.");
                    }
                } catch (Exception e) {
                    toast("PDF save failed: " + e.getMessage());
                }
            }
            pendingLetterPdf = null;
        }
    }

private void uploadPhoto(Uri uri) {
        if (auth.getCurrentUser() == null) { toast("Login करा."); return; }
        toast("Photo upload सुरू आहे...");
        String uid = auth.getCurrentUser().getUid();
        executor.execute(() -> {
            HttpURLConnection connection = null;
            try {
                String boundary = "----IHRAO" + System.currentTimeMillis();
                URL url = new URL("https://api.cloudinary.com/v1_1/" + cloudinaryCloudName + "/image/upload");
                connection = (HttpURLConnection) url.openConnection();
                connection.setDoOutput(true);
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);
                DataOutputStream out = new DataOutputStream(connection.getOutputStream());
                writeField(out, boundary, "upload_preset", cloudinaryUploadPreset);
                out.writeBytes("--" + boundary + "\r\n");
                out.writeBytes("Content-Disposition: form-data; name=\"file\"; filename=\"member.jpg\"\r\n");
                out.writeBytes("Content-Type: application/octet-stream\r\n\r\n");
                InputStream in = getContentResolver().openInputStream(uri);
                byte[] buffer = new byte[4096];
                int len;
                while ((len = in.read(buffer)) != -1) out.write(buffer, 0, len);
                in.close();
                out.writeBytes("\r\n--" + boundary + "--\r\n");
                out.flush();
                out.close();
                int response = connection.getResponseCode();
                InputStream responseStream = response >= 200 && response < 300 ?
                        connection.getInputStream() : connection.getErrorStream();
                java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();
                byte[] b = new byte[2048];
                while ((len = responseStream.read(b)) != -1) bytes.write(b, 0, len);
                responseStream.close();
                String result = new String(bytes.toByteArray(), "UTF-8");
                if (response < 200 || response >= 300) throw new Exception("Cloudinary HTTP " + response + ": " + result);
                org.json.JSONObject json = new org.json.JSONObject(result);
                String imageUrl = json.getString("secure_url");
                runOnUiThread(() -> db.collection("Members").document(uid)
                        .update("photoUrl", imageUrl)
                        .addOnSuccessListener(v -> { toast("Photo uploaded"); reloadMemberProfile(); })
                        .addOnFailureListener(e -> toast("Photo saved नाही. Firestore Rules मध्ये photoUrl update परवानगी आवश्यक: " + e.getMessage())));
            } catch (Exception e) {
                runOnUiThread(() -> toast("Photo upload failed: " + e.getMessage()));
            } finally {
                if (connection != null) connection.disconnect();
            }
        });
    }

private void writeField(DataOutputStream out, String boundary, String name, String value) throws Exception {
    out.writeBytes("--" + boundary + "\r\n");
    out.writeBytes("Content-Disposition: form-data; name=\"" + name + "\"\r\n\r\n");
    out.writeBytes(value + "\r\n");
}

@Override
protected void onDestroy() {
    super.onDestroy();
    executor.shutdown();
}
}
