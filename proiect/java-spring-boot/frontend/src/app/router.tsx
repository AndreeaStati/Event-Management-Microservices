import { createBrowserRouter } from "react-router-dom";
import PublicLayout from "./layouts/PublicLayout";
import DashboardLayout from "./layouts/DashboardLayout";

import Home from "../pages/Home";
import Login from "../pages/Login";
import EventDetails from "../pages/event/EventDetails";
import PacketDetails from "../pages/packet/PacketDetails";
import NotFound from "../pages/NotFound";

import Users from "../pages/admin/Users";
import OwnerDashboard from "../pages/owner/OwnerDashboard";
import OwnerEventForm from "../pages/owner/OwnerEventForm";
import OwnerPacketForm from "../pages/owner/OwnerPacketForm";

import ClientDashboard from "../pages/client/ClientDashboard";
import MyTickets from "../pages/client/MyTickets";
import Profile from "../pages/client/Profile";

import RequireRole from "../auth/RequireRole";
import { Role } from "../auth/roles";

export const router = createBrowserRouter([
  {
    element: <PublicLayout />,
    children: [
      { path: "/", element: <Home /> },
      { path: "/login", element: <Login /> },
      { path: "/events/:id", element: <EventDetails /> },
      { path: "/packets/:id", element: <PacketDetails /> },
    ],
  },

  {
    path: "/admin",
    element: (
      <RequireRole allowed={[Role.ADMIN]}>
        <DashboardLayout />
      </RequireRole>
    ),
    children: [{ path: "users", element: <Users /> }],
  },

  {
    path: "/owner",
    element: (
      <RequireRole allowed={[Role.OWNER_EVENT]}>
        <DashboardLayout />
      </RequireRole>
    ),
    children: [
      { index: true, element: <OwnerDashboard /> },

      // events
      { path: "events/new", element: <OwnerEventForm mode="create" /> },
      { path: "events/:id/edit", element: <OwnerEventForm mode="edit" /> },

      // packets
      { path: "packets/new", element: <OwnerPacketForm mode="create" /> },
      { path: "packets/:id/edit", element: <OwnerPacketForm mode="edit" /> },
    ],
  },

  {
    path: "/client",
    element: (
      <RequireRole allowed={[Role.CLIENT]}>
        <DashboardLayout />
      </RequireRole>
    ),
    children: [
      { index: true, element: <ClientDashboard /> },
      { path: "my-tickets", element: <MyTickets /> },
      { path: "profile", element: <Profile /> },
    ],
  },

  { path: "*", element: <NotFound /> },
]);
