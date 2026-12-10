package scenarios;

import com.jayway.jsonpath.JsonPath;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.RequestOptions;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.List;

public class ApiTesting {
    @Test
    public void e2eTesting(){
        HashMap <Object, Object> loginpayload = new HashMap<>();
        loginpayload.put("email", "d.veenu2@gmail.com");
        loginpayload.put("password", "Icecream@1234");
        Playwright playwright = Playwright.create();
        APIRequestContext apirequest = playwright.request().newContext();
        APIResponse apiresponse = apirequest.post("https://api.eventhub.rahulshettyacademy.com/api/auth/login",
                RequestOptions.create().setData(loginpayload));
        Assert.assertTrue(apiresponse.ok());

        String token = JsonPath.read(apiresponse.text(), "$.token");
        System.out.println(token);

        HashMap <Object, Object> eventPayload = new HashMap<>();
        eventPayload.put("title", "Playwright API Testing33");
        eventPayload.put("description", "api");
        eventPayload.put("category", "Workshop");
        eventPayload.put("venue", "Kuruku theru");
        eventPayload.put("city", "Dubai");
        eventPayload.put("eventDate", "2026-12-25T05:41:00.000Z");;
        eventPayload.put("price", 10);
        eventPayload.put("totalSeats", 1000);
        System.out.println(eventPayload);
        APIResponse apieventresponse = apirequest.post("https://api.eventhub.rahulshettyacademy.com/api/events",
                RequestOptions.create().setHeader("Authorization", "Bearer "+token)
                        .setData(eventPayload));

        int status = apieventresponse.status();
        System.out.println(status);
        Assert.assertTrue(apieventresponse.ok(), "Create event is success");
        int eventid = JsonPath.read(apieventresponse.text(),"$.data.id");
        System.out.println(eventid);

        //Get
        APIResponse eventList = apirequest.get("https://api.eventhub.rahulshettyacademy.com/api/events",
                RequestOptions.create()
                        .setQueryParam("page", "1")
                        .setQueryParam("limit", "12")
                .setHeader("Authorization" , "Bearer "+token));
          Assert.assertTrue(eventList.ok());
         List<Integer> retrieveAllEvents = JsonPath.read(eventList.text(), "$.data[*].id");
         System.out.println(retrieveAllEvents);
         Assert.assertTrue(retrieveAllEvents.contains(eventid));

         //Delete
        APIResponse deleteResponse = apirequest.delete("https://api.eventhub.rahulshettyacademy.com/api/events/" + eventid,
                RequestOptions.create().setHeader("Authorization" , "Bearer "+token));
//        deleteResponse.url()
        int deletestaus = deleteResponse.status();
        System.out.println(deletestaus);
        Assert.assertTrue(deleteResponse.ok());


        APIResponse eventListDelete = apirequest.get("https://api.eventhub.rahulshettyacademy.com/api/events",
                RequestOptions.create()
                        .setQueryParam("page", "1")
                        .setQueryParam("limit", "12")
                        .setHeader("Authorization" , "Bearer "+token));
        Assert.assertTrue(eventListDelete.ok());
        List<Integer> alleventList = JsonPath.read(eventListDelete.text(), "$.data[*].id");
        System.out.println(alleventList);
        Assert.assertFalse(alleventList.contains(eventid));

    }
}
