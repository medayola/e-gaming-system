<#include "../layout/header.ftl">

<tr>
    <td class="container-padding content" align="left">
        <br>

        <div class="title">Contact Us</div>
        <br>

        <div class="body-text">

            <br/>
            <span>Dear Support,</span>
            <br/>
            <br/>
            You have just received a message from <br/>

            <br/><b>Email - </b> <span>${headers.requesterEmail}</span>
            <br/><b>Name - </b> <span>${headers.requesterName}</span>
            <br/><b>Phone Number - </b> <span>${headers.requesterPhoneNumber}</span>
            <br/><b>Subject - </b> <span>${headers.requesterSubject}</span>
            <br/><b>Message - </b> <span>${headers.requesterMessage}</span>

            <br/>

            <p/>
            <p/>

            Thanks.

        <#include "../layout/signature.ftl">

        </div>


    </td>
</tr>

<#include "../layout/footer.ftl">