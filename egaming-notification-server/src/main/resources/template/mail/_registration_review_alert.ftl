<#include "../layout/header.ftl">

<tr>
    <td class="container-padding content" align="left">
        <br>

        <div class="title">Stakeholder Registration Notification</div>
        <br>

        <div class="body-text">

            <br/>
            <span>Dear <strong>${headers.firstName}</strong>,</span>
            <br/>
            <br/>
            Thank you for your interest in participating in the ${headers.schemeName}. This is to inform you
            that your submitted registration details has been reviewed with a
            <span style="font-weight: bold; color: red;">${headers.regStatus}</span> status.
            <br/>
            <br/>
            <strong>Reason</strong>:
            <br/>
            <br/>
            ${headers.reason}
            <br/>
            <br/>

            Sincerely,
            <br />
            <br />
            <p>
            Evaluating Officer<br />
            ${headers.evaluationOffice}
            <p/>

        <#include "../layout/signature.ftl">

        </div>


    </td>
</tr>

<#include "../layout/footer.ftl">